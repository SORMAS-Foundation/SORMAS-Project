import re
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
API_SRC = REPO / "sormas-api/src/main/java"
APP_SRC = REPO / "sormas-app/app/src/main/java"
PARITY_AREAS = REPO / "sormas-app/app/src/sharedTest/java/de/symeda/sormas/app/backend/parity/ParityAreas.java"
DATABASE_HELPER = APP_SRC / "de/symeda/sormas/app/backend/common/DatabaseHelper.java"

FIELD = re.compile(r"^\tprivate ((?!static |final )[\w.<>, ?]+?) (\w+)(?: = [^;]*)?;", re.M)
SCALARS = {"String", "Date", "Boolean", "boolean", "Integer", "int", "Long", "long", "Float", "float", "Double", "double"}
SQL_TYPES = {
    "Date": "timestamp", "Boolean": "boolean", "boolean": "boolean", "Integer": "integer", "int": "integer",
    "Float": "float8", "float": "float8", "Double": "float8", "double": "float8", "Long": "bigint", "long": "bigint",
}
JSON_IMPORTS = [
    "import java.lang.reflect.Type;", "import java.util.Collections;", "import java.util.HashMap;",
    "import java.util.HashSet;", "import java.util.Map;", "import java.util.Set;", "import java.util.TreeMap;",
    "import java.util.stream.Collectors;", "import javax.persistence.Transient;",
    "import com.google.gson.Gson;", "import com.google.gson.reflect.TypeToken;",
]


def index_sources(root):
    return {path.stem: path for path in root.rglob("*.java")}


API_FILES = index_sources(API_SRC)
APP_FILES = index_sources(APP_SRC)


def package_of(path):
    return re.search(r"^package ([\w.]+);", path.read_text(), re.M).group(1)


def is_enum(type_name):
    path = API_FILES.get(type_name)
    return path is not None and re.search(r"\benum " + type_name + r"\b", path.read_text()) is not None


def area_block(dto_name):
    text = PARITY_AREAS.read_text()
    start = text.index("area(%s.class" % dto_name)
    end = text.index(".build()", start)
    return text[start:end]


def known_gaps(block):
    gaps = re.search(r"\.gaps\((.*?)\)\s*(?=\.|$)", block, re.S)
    return re.findall(r'"([^"]+)"', gaps.group(1))[1:] if gaps else []


# Braces inside annotations like @Diseases(value = { ... }) are not boundaries
DECLARATION_END = re.compile(r";|^\t?\}[ \t]*$|^\S[^\n]*\{[ \t]*$", re.M)


def annotation_window_start(text, field_start):
    ends = [end.end() for end in DECLARATION_END.finditer(text, 0, field_start)]
    return ends[-1] if ends else 0


def dto_fields(dto_name):
    fields = {}
    name = dto_name
    while name in API_FILES:
        text = API_FILES[name].read_text()
        for match in FIELD.finditer(text):
            type_name, field = match.group(1).strip(), match.group(2)
            if type_name.startswith("transient ") or field in fields:
                continue
            annotations = text[annotation_window_start(text, match.start()):match.start()]
            fields[field] = (type_name, annotations, text)
        parent = re.search(r"\bclass " + name + r"\b[^{]*?\bextends (\w+)", text)
        name = parent.group(1) if parent else None
    return fields


def accessor_prefix(text, field, type_name):
    suffix = field[0].upper() + field[1:]
    if type_name in ("Boolean", "boolean") and re.search(r"\bis" + suffix + r"\(", text):
        return "is", suffix
    return "get", suffix


def collection_kind(type_name):
    set_match = re.fullmatch(r"Set<(\w+)>", type_name)
    if set_match and is_enum(set_match.group(1)):
        return "Set", set_match.group(1), None
    map_match = re.fullmatch(r"Map<(\w+), ?([\w.<>, ]+)>", type_name)
    if map_match:
        key, value = map_match.groups()
        if not is_enum(key):
            sys.exit("%s: only enum-keyed maps can be stored as JSON" % type_name)
        return "Map", key, value
    return None


def classify(type_name):
    if type_name in SCALARS:
        return "scalar"
    if is_enum(type_name):
        return "enum"
    if collection_kind(type_name):
        return "json"
    return "manual"


def string_length(annotations):
    if "CHARACTER_LIMIT_TEXT" in annotations:
        return "text"
    if "CHARACTER_LIMIT_BIG" in annotations:
        return "CHARACTER_LIMIT_BIG"
    return "CHARACTER_LIMIT_DEFAULT"


def sql_type(kind, type_name, annotations):
    if kind in ("enum", "json") or type_name == "String":
        length = string_length(annotations) if kind == "scalar" else ("text" if kind == "json" else None)
        return {"text": "text", "CHARACTER_LIMIT_BIG": "varchar(512)"}.get(length, "varchar(255)")
    return SQL_TYPES[type_name]


def column_annotation(kind, type_name, annotations):
    if kind == "enum":
        return "@Enumerated(EnumType.STRING)"
    if kind == "json":
        return '@Column(columnDefinition = "text")'
    if type_name == "String":
        length = string_length(annotations)
        return '@Column(columnDefinition = "text")' if length == "text" else "@Column(length = %s)" % length
    if type_name == "Date":
        return "@DatabaseField(dataType = DataType.DATE_LONG)"
    if type_name in ("Float", "float", "Double", "double"):
        return '@Column(columnDefinition = "float8")'
    return "@DatabaseField"


def entity_field_code(field, type_name, kind, annotations, prefix, suffix):
    if kind == "json":
        return json_field_code(field, type_name, suffix)
    return "\n".join([
        "\t" + column_annotation(kind, type_name, annotations),
        "\tprivate %s %s;" % (type_name, field),
        "",
        "\tpublic %s %s%s() {" % (type_name, prefix, suffix),
        "\t\treturn %s;" % field,
        "\t}",
        "",
        "\tpublic void set%s(%s %s) {" % (suffix, type_name, field),
        "\t\tthis.%s = %s;" % (field, field),
        "\t}",
    ])


def json_field_code(field, type_name, suffix):
    collection, element, value = collection_kind(type_name)
    json_field = field + "Json"
    if collection == "Set":
        empty, copy = "new HashSet<>()", "new HashSet<>(%s)" % field
        read = "Collections.unmodifiableSet(%s)" % field
        serialize = "%s.stream().map(%s::name).sorted().collect(Collectors.toList())" % (field, element)
    else:
        empty, copy = "new HashMap<>()", "new HashMap<>(%s)" % field
        read = "Collections.unmodifiableMap(%s)" % field
        serialize = "byName"
    return "\n".join([
        '\t@Column(columnDefinition = "text")',
        "\tprivate String %s;" % json_field,
        "\t@Transient",
        "\tprivate %s %s;" % (type_name, field),
        "",
        "\tpublic String get%sJson() {" % suffix,
        "\t\treturn %s;" % json_field,
        "\t}",
        "",
        "\tpublic void set%sJson(String %s) {" % (suffix, json_field),
        "\t\tthis.%s = %s;" % (json_field, json_field),
        "\t\tthis.%s = null;" % field,
        "\t}",
        "",
        "\t@Transient // Needed for merge logic",
        "\tpublic %s get%s() {" % (type_name, suffix),
        "\t\tif (%s == null) {" % field,
        "\t\t\tType type = new TypeToken<%s>() {" % type_name,
        "\t\t\t}.getType();",
        "\t\t\t%s = new Gson().fromJson(%s, type);" % (field, json_field),
        "\t\t}",
        "\t\tif (%s == null) {" % field,
        "\t\t\t%s = %s;" % (field, empty),
        "\t\t}",
        "\t\treturn %s;" % read,
        "\t}",
        "",
        "\tpublic void set%s(%s %s) {" % (suffix, type_name, field),
        "\t\tif (%s == null) {" % field,
        "\t\t\tthis.%s = null;" % field,
        "\t\t\tthis.%s = null;" % json_field,
        "\t\t} else {",
        "\t\t\tthis.%s = %s;" % (field, copy),
    ] + ([
        "\t\t\t// Keys by name, because an enum's toString() may be a caption",
        "\t\t\tMap<String, %s> byName = new TreeMap<>();" % value,
        "\t\t\t%s.forEach((key, value) -> byName.put(key.name(), value));" % field,
    ] if collection == "Map" else []) + [
        "\t\t\tthis.%s = new Gson().toJson(%s);" % (json_field, serialize),
        "\t\t}",
        "\t}",
    ])


def entity_info(block, entity_name):
    text = APP_FILES[entity_name].read_text()
    table = re.search(r'TABLE_NAME = "(\w+)"', text) or re.search(r'tableName = "(\w+)"', text)
    return table.group(1)


def mapper_params(entity_name, dto_name):
    for path in APP_FILES.values():
        text = path.read_text()
        match = re.search(r"fillInnerFromAdo\(%s (\w+), %s (\w+)\)" % (dto_name, entity_name), text)
        if match:
            dto_param, ado_param = match.groups()
            to_dto = re.search(r"fillInnerFromDto\(%s (\w+), %s (\w+)\)" % (entity_name, dto_name), text)
            return path.name, to_dto.groups(), (dto_param, ado_param)
    sys.exit("no mapper found for %s -> %s" % (dto_name, entity_name))


def import_lines(types):
    lines = set()
    for type_name in types:
        for part in re.findall(r"\w+", type_name):
            if is_enum(part):
                lines.add("import %s.%s;" % (package_of(API_FILES[part]), part))
    if any(collection_kind(type_name) for type_name in types):
        lines.update(JSON_IMPORTS)
    return sorted(lines)


def main():
    if len(sys.argv) != 2:
        sys.exit("usage: python3 -I generate.py <DtoSimpleName>")
    dto_name = sys.argv[1]
    block = area_block(dto_name)
    entity_name = re.search(r"area\(%s\.class, (\w+)\.class\)" % dto_name, block).group(1)
    stored_as = dict(re.findall(r'\.storedAs\("(\w+)", "(\w+)"\)', block))
    gaps = known_gaps(block)
    fields = dto_fields(dto_name)
    table = entity_info(block, entity_name)
    mapper_file, (ado_target, dto_source), (dto_target, ado_source) = mapper_params(entity_name, dto_name)

    entity_code, columns, from_dto, from_ado, imports = [], [], [], [], []
    for gap in gaps:
        if gap not in fields:
            sys.exit("%s is a known gap but not a field of %s or its superclasses" % (gap, dto_name))
        type_name, annotations, text = fields[gap]
        kind = classify(type_name)
        entity_property = stored_as.get(gap, gap)
        if kind == "manual":
            todo = "// TODO manual: %s %s" % (gap, type_name)
            for section in (entity_code, columns, from_dto, from_ado):
                section.append(todo)
            continue
        prefix, suffix = accessor_prefix(text, gap, type_name)
        entity_suffix = entity_property[0].upper() + entity_property[1:]
        entity_code.append(entity_field_code(entity_property, type_name, kind, annotations, prefix, entity_suffix))
        column = entity_property + "Json" if kind == "json" else entity_property
        columns.append('parityColumnsAdded |= addColumnIfMissing("%s", "%s", "%s");' % (table, column, sql_type(kind, type_name, annotations)))
        from_dto.append("%s.set%s(%s.%s%s());" % (ado_target, entity_suffix, dto_source, prefix, suffix))
        from_ado.append("%s.set%s(%s.%s%s());" % (dto_target, suffix, ado_source, prefix, entity_suffix))
        imports.append(type_name)

    sections = [
        ("1. Entity %s (%s)" % (entity_name, entity_name + ".java"), "\n\n".join(entity_code), import_lines(imports)),
        ("2. DatabaseHelper case 364 (%s)" % DATABASE_HELPER.name, "\n".join(columns), []),
        ("3. %s.fillInnerFromDto" % mapper_file, "\n".join(from_dto), []),
        ("4. %s.fillInnerFromAdo" % mapper_file, "\n".join(from_ado), []),
    ]
    for title, body, needed_imports in sections:
        print("=== %s ===" % title)
        for line in needed_imports:
            print(line)
        print(body + "\n")


main()

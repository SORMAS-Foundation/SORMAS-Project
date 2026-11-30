package de.symeda.sormas.app.backend.common;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public final class UuidsJson {

	private static final Type UUID_LIST = new TypeToken<List<String>>() {
	}.getType();

	private UuidsJson() {
	}

	public static String toJson(Collection<String> uuids) {
		return uuids == null ? null : new Gson().toJson(new ArrayList<>(uuids));
	}

	public static String toSortedJson(Collection<String> uuids) {
		return uuids == null ? null : new Gson().toJson(uuids.stream().sorted().collect(Collectors.toList()));
	}

	public static List<String> fromJson(String json) {
		return json == null ? null : new Gson().fromJson(json, UUID_LIST);
	}

	public static <ADO extends AbstractDomainObject> List<ADO> resolve(String json, AbstractAdoDao<ADO> dao) {
		List<String> uuids = fromJson(json);
		if (uuids == null) {
			return new ArrayList<>();
		}
		return uuids.stream().map(dao::queryUuid).filter(Objects::nonNull).collect(Collectors.toList());
	}
}

/*
 * SORMAS® - Surveillance Outbreak Response Management & Analysis System
 * Copyright © 2016-2026 SORMAS Foundation gGmbH
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */

package de.symeda.sormas.backend.epipulse.disease;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.api.epipulse.EpipulseDiseaseExportEntryDto;
import de.symeda.sormas.api.epipulse.EpipulseMapping;
import de.symeda.sormas.api.epipulse.EpipulseSubjectCode;
import de.symeda.sormas.backend.epipulse.fieldmodel.ExportContext;
import de.symeda.sormas.backend.epipulse.fieldmodel.FieldModel;
import de.symeda.sormas.backend.epipulse.fieldmodel.ValueDef;

/**
 * Reading the subject code and data source of an export row (#14472): both can be entered when the export is created. The
 * entered subject code is only written to the {@code SubjectCode} column; the row is built by the rules of the subject
 * code the export was created for.
 */
class CommonFieldsSubjectCodeTest {

	@Test
	void shouldWriteASubjectCodeThatIsNotOneOfTheKnownCodes() {

		EpipulseDiseaseExportEntryDto entry = read(EpipulseSubjectCode.SYPH, "SYPH-NEW", "LU-MANUAL");

		assertEquals("SYPH-NEW", EpipulseMapping.subjectCode(entry));
		assertEquals("LU-MANUAL", EpipulseMapping.dataSource(entry));
		assertEquals(EpipulseSubjectCode.SYPH, entry.getSubjectCode());
		assertEquals(diseaseOf(EpipulseSubjectCode.SYPH), EpipulseMapping.disease(entry));
	}

	@Test
	void shouldKeepTheRulesOfTheSelectedCodeWhenAnotherKnownCodeIsEntered() {

		EpipulseDiseaseExportEntryDto entry = read(EpipulseSubjectCode.SYPH, "MEAS", "LU-SYSTEM1");

		assertEquals("MEAS", EpipulseMapping.subjectCode(entry));
		assertEquals(EpipulseSubjectCode.SYPH, entry.getSubjectCode());
		assertEquals(diseaseOf(EpipulseSubjectCode.SYPH), EpipulseMapping.disease(entry));
	}

	@Test
	void shouldWriteTheCodeOfTheSelectedSubjectCodeWhenItIsNotChanged() {

		EpipulseDiseaseExportEntryDto entry = read(EpipulseSubjectCode.CONSYPH, "CONSYPH", "LU-SYSTEM1");

		assertEquals("CONSYPH", EpipulseMapping.subjectCode(entry));
		assertEquals(EpipulseSubjectCode.CONSYPH, entry.getSubjectCode());
	}

	@Test
	void shouldFailForARowWithoutSubjectCode() {

		assertThrows(IllegalStateException.class, () -> read(EpipulseSubjectCode.SYPH, " ", "LU-SYSTEM1"));
		assertThrows(IllegalStateException.class, () -> read(null, "SYPH", "LU-SYSTEM1"));
	}

	private static String diseaseOf(EpipulseSubjectCode subjectCode) {

		EpipulseDiseaseExportEntryDto entry = new EpipulseDiseaseExportEntryDto();
		entry.setSubjectCode(subjectCode);
		return EpipulseMapping.disease(entry);
	}

	/**
	 * Reads a row that holds only the given subject code and data source, through the readers every export uses.
	 *
	 * @param selectedSubjectCode
	 *            the subject code the export was created for
	 * @param enteredSubjectCode
	 *            the subject code entered for the export, as the query returns it in every row
	 */
	private static EpipulseDiseaseExportEntryDto read(EpipulseSubjectCode selectedSubjectCode, String enteredSubjectCode, String datasource) {

		List<ValueDef> fields = new ArrayList<>();
		CommonFields.addOperationalFields(fields);
		FieldModel model = new FieldModel(fields, null, 0);

		List<String> columns = Arrays.asList(model.buildSelectColumns().split(", "));
		Object[] row = new Object[columns.size()];
		row[position(columns, "subject_code")] = enteredSubjectCode;
		row[position(columns, "datasource")] = datasource;

		EpipulseDiseaseExportEntryDto entry = new EpipulseDiseaseExportEntryDto();
		model.readInto(entry, row, new ExportContext("LU", selectedSubjectCode, Collections.emptyList()));
		return entry;
	}

	private static int position(List<String> columns, String alias) {

		for (int i = 0; i < columns.size(); i++) {
			if (columns.get(i).endsWith(" AS " + alias)) {
				return i;
			}
		}
		throw new AssertionError("No column " + alias + " in " + columns);
	}
}

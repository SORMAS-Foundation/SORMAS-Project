package de.symeda.sormas.app.backend.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.j256.ormlite.support.ConnectionSource;
import com.j256.ormlite.table.TableUtils;

import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;

import de.symeda.sormas.app.TestEntityCreator;
import de.symeda.sormas.app.TestHelper;
import de.symeda.sormas.app.backend.caze.Case;
import de.symeda.sormas.app.backend.config.ConfigProvider;
import de.symeda.sormas.app.backend.sample.DrugSusceptibility;

@RunWith(AndroidJUnit4.class)
public class DatabaseUpgradeTest {

	private DatabaseHelper helper;
	private SQLiteDatabase db;
	private ConnectionSource connectionSource;

	@Before
	public void initTest() {
		TestHelper.initTestEnvironment(false);
		helper = DatabaseHelper.getInstanceForTest();
		db = helper.getWritableDatabase();
		connectionSource = helper.getConnectionSource();
	}

	@Test
	public void upgradeIsIdempotentForEveryStartVersion() {
		for (int oldVersion = 359; oldVersion < DatabaseHelper.DATABASE_VERSION; oldVersion++) {
			helper.onUpgrade(db, connectionSource, oldVersion, DatabaseHelper.DATABASE_VERSION);
		}
		helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);
		helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);
	}

	@Test
	public void upgradeOnCompleteSchemaDoesNotRequestARepull() {
		db.execSQL("INSERT OR REPLACE INTO config (`key`, value) VALUES ('repullNeeded', 'false');");

		helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);

		ConfigProvider.init(InstrumentationRegistry.getInstrumentation().getTargetContext());
		assertFalse(ConfigProvider.isRepullNeeded());
	}

	@Test
	public void upgradeFrom364RequestsAFullRepull() {
		db.execSQL("INSERT OR REPLACE INTO config (`key`, value) VALUES ('repullNeeded', 'false');");
		recreateTableWithoutColumn("symptoms", "acuteBleeding");
		try {
			helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);

			ConfigProvider.init(InstrumentationRegistry.getInstrumentation().getTargetContext());
			assertTrue(ConfigProvider.isRepullNeeded());
		} finally {
			if (!columnNames("symptoms").contains("acuteBleeding")) {
				db.execSQL("ALTER TABLE symptoms ADD COLUMN acuteBleeding varchar(255);");
			}
		}
	}

	@Test
	public void upgradeFrom364CreatesTheDrugSusceptibilityTableAndLink() throws Exception {
		db.execSQL("INSERT OR REPLACE INTO config (`key`, value) VALUES ('repullNeeded', 'false');");
		recreateTableWithoutColumn("pathogenTest", "drugSusceptibility_id");
		db.execSQL("DROP TABLE drugSusceptibility;");
		try {
			helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);

			assertTrue(columnNames("drugSusceptibility").contains("amikacinMic"));
			assertTrue(columnNames("pathogenTest").contains("drugSusceptibility_id"));
			ConfigProvider.init(InstrumentationRegistry.getInstrumentation().getTargetContext());
			assertTrue(ConfigProvider.isRepullNeeded());
		} finally {
			if (columnNames("drugSusceptibility").isEmpty()) {
				TableUtils.createTableIfNotExists(connectionSource, DrugSusceptibility.class);
			}
			if (!columnNames("pathogenTest").contains("drugSusceptibility_id")) {
				db.execSQL("ALTER TABLE pathogenTest ADD COLUMN drugSusceptibility_id bigint REFERENCES drugSusceptibility(id);");
			}
		}
	}

	@Test
	public void upgradeFrom364AddsTheCaseAndClinicalParityColumns() {
		Map<String, String> columns = new LinkedHashMap<>();
		columns.put("cases", "informationReliability");
		columns.put("contacts", "prescribedDrug");
		columns.put("eventParticipants", "vaccinationStatusLastUpdated");
		columns.put("immunization", "vaccinationInfoSource");
		columns.put("healthConditions", "hivStatus");
		columns.put("hospitalizations", "currentlyHospitalized");
		columns.put("previoushospitalizations", "healthFacilityDepartment");
		columns.put("therapy", "mdrXdrTuberculosis");
		columns.forEach(this::recreateTableWithoutColumn);
		try {
			helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);

			columns.forEach((table, column) -> assertTrue(table + "." + column, columnNames(table).contains(column)));
		} finally {
			columns.forEach((table, column) -> {
				if (!columnNames(table).contains(column)) {
					db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " varchar(255);");
				}
			});
		}
	}

	@Test
	public void upgradeFrom364AddsThePersonEventTaskSampleAndEnvironmentParityColumns() {
		Map<String, String> columns = new LinkedHashMap<>();
		columns.put("person", "livingStatus");
		columns.put("events", "epidemiologicalEvidenceDetailsJson");
		columns.put("tasks", "observerUsersJson");
		columns.put("samples", "deletionReason");
		columns.put("environments", "eventsJson");
		columns.put("environmentSamples", "vectorType");
		columns.forEach(this::recreateTableWithoutColumn);
		try {
			helper.onUpgrade(db, connectionSource, 364, DatabaseHelper.DATABASE_VERSION);

			columns.forEach((table, column) -> assertTrue(table + "." + column, columnNames(table).contains(column)));
		} finally {
			columns.forEach((table, column) -> {
				if (!columnNames(table).contains(column)) {
					db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + " varchar(255);");
				}
			});
		}
	}

	@Test
	public void upgradeFrom360AddsTheCase360Columns() {
		recreateTableWithoutColumn("symptoms", "acuteEncephalitis");
		try {
			assertFalse(columnNames("symptoms").contains("acuteEncephalitis"));

			helper.onUpgrade(db, connectionSource, 360, DatabaseHelper.DATABASE_VERSION);

			assertTrue(columnNames("symptoms").contains("acuteEncephalitis"));
		} finally {
			if (!columnNames("symptoms").contains("acuteEncephalitis")) {
				db.execSQL("ALTER TABLE symptoms ADD COLUMN acuteEncephalitis varchar(255);");
			}
		}
	}

	@Test
	public void upgradeFrom362WithoutOldContactProximityColumnDoesNotThrow() {
		assertFalse(columnNames("contacts").contains("contactProximity"));

		helper.onUpgrade(db, connectionSource, 362, DatabaseHelper.DATABASE_VERSION);

		assertTrue(columnNames("contacts").contains("contactProximities"));
	}

	@Test
	public void upgradeFrom362AddsMissingReplacingSymptomColumnsAndResetsChangeDates() {
		Case caze = TestEntityCreator.createCase();
		db.execSQL("UPDATE cases SET changeDate = 12345 WHERE id = " + caze.getId() + ";");
		recreateTableWithoutColumn("symptoms", "encephalitis");
		try {
			helper.onUpgrade(db, connectionSource, 362, DatabaseHelper.DATABASE_VERSION);

			assertTrue(columnNames("symptoms").contains("encephalitis"));
			assertEquals(0, caseChangeDate(caze));
		} finally {
			if (!columnNames("symptoms").contains("encephalitis")) {
				db.execSQL("ALTER TABLE symptoms ADD COLUMN encephalitis varchar(255);");
			}
		}
	}

	@Test
	public void upgradeFrom362OnCompleteSchemaKeepsChangeDates() {
		Case caze = TestEntityCreator.createCase();
		db.execSQL("UPDATE cases SET changeDate = 12345 WHERE id = " + caze.getId() + ";");

		helper.onUpgrade(db, connectionSource, 362, DatabaseHelper.DATABASE_VERSION);

		assertEquals(12345, caseChangeDate(caze));
	}

	private long caseChangeDate(Case caze) {
		return DatabaseUtils.longForQuery(db, "SELECT changeDate FROM cases WHERE id = " + caze.getId(), null);
	}

	private void recreateTableWithoutColumn(String table, String column) {
		String createSql = DatabaseUtils.stringForQuery(db, "SELECT sql FROM sqlite_master WHERE type = 'table' AND name = ?", new String[] {
			table });
		String tmpTable = table + "_upgrade_test";
		String quotedColumn = "[`\"]?" + Pattern.quote(column) + "[`\"]?\\s";
		String reducedCreateSql = createSql.replaceFirst("(?i)CREATE TABLE\\s+[`\"]?" + table + "[`\"]?", "CREATE TABLE `" + tmpTable + "`")
			.replaceFirst("([(,]\\s*)" + quotedColumn + "[^,]*,\\s*", "$1")
			.replaceFirst(",\\s*" + quotedColumn + "[^,]*?(?=\\s*\\)\\s*$)", "");
		assertFalse(Pattern.compile("\\b" + Pattern.quote(column) + "\\b").matcher(reducedCreateSql).find());

		List<String> keptColumns = columnNames(table);
		keptColumns.remove(column);
		String columnList = "`" + String.join("`, `", keptColumns) + "`";

		db.execSQL("DROP TABLE IF EXISTS `" + tmpTable + "`;");
		db.execSQL(reducedCreateSql);
		db.execSQL("INSERT INTO `" + tmpTable + "` (" + columnList + ") SELECT " + columnList + " FROM `" + table + "`;");
		db.execSQL("DROP TABLE `" + table + "`;");
		db.execSQL("ALTER TABLE `" + tmpTable + "` RENAME TO `" + table + "`;");
	}

	private List<String> columnNames(String table) {
		List<String> names = new ArrayList<>();
		try (Cursor cursor = db.rawQuery("pragma table_info(" + table + ")", null)) {
			int nameIndex = cursor.getColumnIndexOrThrow("name");
			while (cursor.moveToNext()) {
				names.add(cursor.getString(nameIndex));
			}
		}
		return names;
	}
}

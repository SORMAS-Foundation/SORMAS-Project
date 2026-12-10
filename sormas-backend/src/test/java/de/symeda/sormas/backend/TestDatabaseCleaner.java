package de.symeda.sormas.backend;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import de.symeda.junit.cdi.jee.jpa.DatabaseCleaner;

/** Resets the test database before each test that uses persistence. */
public class TestDatabaseCleaner implements DatabaseCleaner {

	@Override
	public void run(Connection connection) throws SQLException {

		if (isPostgres(connection)) {
			// The schema was built once from sormas_schema.sql when the container started and
			// must not be regenerated from the entities. Truncating users also requires
			// truncating diseaseconfiguration because of its change-user foreign key.
			truncateAllTables(connection);
			connection.commit();
			return;
		}

		boolean keepDiseaseConfigurations = false;
		if (AbstractBeanTest.diseaseConfigurationVersion >= 0) {
			try (Statement statement = connection.createStatement();
				ResultSet version = statement.executeQuery(AbstractBeanTest.DISEASE_CONFIGURATION_VERSION_SQL)) {
				keepDiseaseConfigurations = version.next() && version.getLong(1) == AbstractBeanTest.diseaseConfigurationVersion;
			}
		}
		if (!keepDiseaseConfigurations) {
			AbstractBeanTest.diseaseConfigurationVersion = -1;
		}

		// Notifier tests add their own history objects to the shared schema.
		try (Statement statement = connection.createStatement()) {
			statement.execute("DROP TRIGGER IF EXISTS notifier_insert_history");
			statement.execute("DROP TRIGGER IF EXISTS notifier_update_history");
			statement.execute("DROP TABLE IF EXISTS notifier_history");
			statement.execute("SET REFERENTIAL_INTEGRITY FALSE");
			try {
				try (ResultSet tables = connection.getMetaData().getTables(null, connection.getSchema(), "%", new String[] { "BASE TABLE" })) {
					while (tables.next()) {
						String table = tables.getString("TABLE_NAME");
						if (!keepDiseaseConfigurations || !table.equalsIgnoreCase("diseaseconfiguration")) {
							statement.addBatch("TRUNCATE TABLE " + quoteIdentifier(table) + " RESTART IDENTITY");
						}
					}
				}
				try (ResultSet sequences = statement.executeQuery(
					"SELECT sequence_name, start_value FROM information_schema.sequences WHERE sequence_schema = CURRENT_SCHEMA")) {
					while (sequences.next()) {
						String sequence = sequences.getString(1);
						if (!keepDiseaseConfigurations || !sequence.equalsIgnoreCase("entity_seq")) {
							statement.addBatch("ALTER SEQUENCE " + quoteIdentifier(sequence) + " RESTART WITH " + sequences.getLong(2));
						}
					}
				}
				statement.executeBatch();
			} finally {
				statement.execute("SET REFERENTIAL_INTEGRITY TRUE");
			}
		}
		connection.commit();
	}

	private static String quoteIdentifier(String name) {
		return "\"" + name.replace("\"", "\"\"") + "\"";
	}

	private static void truncateAllTables(Connection connection) throws SQLException {
		StringBuilder tables = new StringBuilder();
		try (Statement statement = connection.createStatement();
			ResultSet rs = statement.executeQuery(
				"SELECT tablename FROM pg_tables WHERE schemaname = 'public' ORDER BY tablename")) {
			while (rs.next()) {
				if (tables.length() > 0) {
					tables.append(", ");
				}
				tables.append('"').append(rs.getString(1)).append('"');
			}
		}

		if (tables.length() == 0) {
			return;
		}

		try (Statement statement = connection.createStatement()) {
			// versioning triggers would otherwise copy every deleted row into the history tables
			statement.execute("SET session_replication_role = replica");
			statement.execute("TRUNCATE TABLE " + tables + " RESTART IDENTITY CASCADE");
			statement.execute("SET session_replication_role = DEFAULT");
		}
	}

	private static boolean isPostgres(Connection connection) throws SQLException {
		return connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgres");
	}
}

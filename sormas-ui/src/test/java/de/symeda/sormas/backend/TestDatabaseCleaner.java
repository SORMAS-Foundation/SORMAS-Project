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
		// Notifier tests add their own history objects to the shared schema.
		try (Statement statement = connection.createStatement()) {
			statement.execute("DROP TABLE IF EXISTS notifier_history");
			statement.execute("SET REFERENTIAL_INTEGRITY FALSE");
			try {
				try (ResultSet tables = connection.getMetaData().getTables(null, connection.getSchema(), "%", new String[] { "BASE TABLE" })) {
					while (tables.next()) {
						statement.addBatch("TRUNCATE TABLE " + quoteIdentifier(tables.getString("TABLE_NAME")) + " RESTART IDENTITY");
					}
				}
				try (ResultSet sequences = statement.executeQuery(
					"SELECT sequence_name, start_value FROM information_schema.sequences WHERE sequence_schema = CURRENT_SCHEMA")) {
					while (sequences.next()) {
						statement.addBatch("ALTER SEQUENCE " + quoteIdentifier(sequences.getString(1)) + " RESTART WITH " + sequences.getLong(2));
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
}

package pl.piotrtrybala.database.storage;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class MetadataSchemaLoader {

    private static final Logger LOGGER = LogManager.getLogger(MetadataSchemaLoader.class.getName());

    private static final String DEFAULT_SCHEMA_RESOURCE = "/metadata.sql";

    public MetadataSchemaLoader() {
    }

    public void load() throws SQLException, IOException {
        LOGGER.info("loading new schema...");
        loadIfNeeded(DEFAULT_SCHEMA_RESOURCE);
    }

    public void loadIfNeeded(String resourcePath) throws SQLException, IOException {
        if (isLoaded()) {
            return;
        }
        LOGGER.info("no schema found, loading...");
        String sql = readResource(resourcePath);
        LOGGER.info("loaded schema");
        executeScript(sql);
    }

    private String readResource(String resourcePath) throws IOException {
        try (InputStream in = MetadataSchemaLoader.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                throw new IOException("Schema resource not found on classpath: " + resourcePath);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public boolean isLoaded() throws SQLException {
        String checkSql = """
                SELECT COUNT(*)
                FROM sqlite_master
                WHERE type = 'table'
                  AND name NOT LIKE 'sqlite_%'
                """;

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(checkSql);
             ResultSet rs = stmt.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    private void executeScript(String sql) throws SQLException {
        try (Connection connection = ConnectionManager.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            try {
                connection.setAutoCommit(false);

                for (String rawStatement : sql.split(";")) {
                    String statement = stripLeadingComments(rawStatement).trim();
                    if (statement.isEmpty()) {
                        continue;
                    }
                    try (Statement stmt = connection.createStatement()) {
                        stmt.execute(statement);
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            } finally {
                try {
                    if (!connection.isClosed()) {
                        connection.setAutoCommit(autoCommit);
                    }
                } catch (SQLException ignored) {}
            }
        }
    }

    private String stripLeadingComments(String chunk) {
        StringBuilder sb = new StringBuilder();
        for (String line : chunk.split("\\R")) {
            String trimmedLine = line.trim();
            if (!trimmedLine.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

}

package pl.piotrtrybala.database.engine.storage.metadata;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.sqlite.SQLiteException;
import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.StorageUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;

public class MetadataSchemaLoader implements SchemaLoader {

    private static final Logger LOGGER = LogManager.getLogger(MetadataSchemaLoader.class);

    private static final String DEFAULT_SCHEMA_FILE = "/metadata2.sql";

    public MetadataSchemaLoader() {
    }

    @Override
    public void load() throws IOException, SQLException {
        LOGGER.info("trying to load metadata schema...");
        loadMetadataSchema(DEFAULT_SCHEMA_FILE);
    }

    private void loadMetadataSchema(String path) throws IOException, SQLException {
        if (this.isLoaded()) {
            LOGGER.info("schema is already loaded");
            return;
        }

        String metadataSchemaSource = this.readResource(path);
        this.createSchema(metadataSchemaSource);
    }

    private String readResource(String path) throws IOException {
        try (InputStream in = MetadataSchemaLoader.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("metadata schema source is not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void createSchema(String schema) throws SQLException {

        try (Connection connection = ConnectionManager.getConnection()) {
            boolean autoCommit = connection.getAutoCommit();
            try {
                connection.setAutoCommit(false);

                for (String statement : StorageUtils.splitSqlStatements(schema)) {
                    try (Statement stmt = connection.createStatement()) {
                        stmt.execute(statement);
                    }
                }
            } catch (SQLException e) {
                LOGGER.error("failed to load schema statement: {}", e.getMessage());
                try {
                    connection.rollback();
                } catch (SQLiteException re) {
                    e.addSuppressed(re);
                }
                throw e;
            } finally {
                try {
                    if (!connection.isClosed()) {
                        connection.setAutoCommit(autoCommit);
                    }
                } catch (SQLiteException ignored) {
                }
            }
        }

    }

    @Override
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
}

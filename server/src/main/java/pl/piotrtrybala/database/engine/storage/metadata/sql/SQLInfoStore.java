package pl.piotrtrybala.database.engine.storage.metadata.sql;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.engine.storage.ConnectionManager;
import pl.piotrtrybala.database.engine.storage.RepositoryException;
import pl.piotrtrybala.database.engine.storage.metadata.stores.InfoStore;

import java.sql.*;

public class SQLInfoStore implements InfoStore {

    private final Logger LOGGER = LogManager.getLogger(SQLInfoStore.class);

    public SQLInfoStore() {}

    @Override
    public long getSequence() throws RepositoryException {
        String sql = "SELECT applied_seq FROM storage_info WHERE id = 1";

        try (Connection connection = ConnectionManager.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet result = stmt.executeQuery()) {
            return result.next() ? result.getLong("applied_seq") : 0;
        } catch (SQLException e) {
            throw new RepositoryException("Failed to read applied sequence: " + e.getMessage());
        }
    }

    @Override
    public void updateSequence(long newSeq) throws RepositoryException {
        String sql = """
            INSERT INTO storage_info (id, applied_seq)
            VALUES (1, ?)
            ON CONFLICT (id) DO UPDATE
            SET applied_seq = MAX(applied_seq, excluded.applied_seq)
            """;

        try (Connection connection = ConnectionManager.getConnection(); PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setLong(1, newSeq);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Failed to update applied sequence to " + newSeq);
        }
    }
}

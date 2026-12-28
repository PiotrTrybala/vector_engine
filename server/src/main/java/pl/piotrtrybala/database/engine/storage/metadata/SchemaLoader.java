package pl.piotrtrybala.database.engine.storage.metadata;

import java.io.IOException;
import java.sql.SQLException;

public interface SchemaLoader {
    void load() throws IOException, SQLException;
    boolean isLoaded() throws SQLException;
}

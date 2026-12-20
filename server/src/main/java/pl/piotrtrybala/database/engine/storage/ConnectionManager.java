package pl.piotrtrybala.database.engine.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionManager {
    private static final HikariDataSource source;

    static {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:metadata.db");

        config.setMaximumPoolSize(10);
        config.setAutoCommit(true);

        config.addDataSourceProperty("journal_mode", "WAL");
        config.addDataSourceProperty("foreign_keys", "ON");
        config.addDataSourceProperty("synchronous", "NORMAL");

        source = new HikariDataSource(config);
    }

    private ConnectionManager() {}

    public static Connection getConnection() throws SQLException {
        return source.getConnection();
    }

    public static DataSource getDataSource() {
        return source;
    }

    public static void shutdown() {
        if (!source.isClosed()){
            source.close();
        }
    }
}

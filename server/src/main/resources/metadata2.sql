PRAGMA journal_mode = WAL;
PRAGMA foreign_keys = ON;

-- info table
CREATE TABLE IF NOT EXISTS storage_info(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    applied_seq INTEGER NOT NULL DEFAULT 0
);

-- users table
CREATE TABLE IF NOT EXISTS users(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT NOT NULL UNIQUE,
    password TEXT NOT NULL,
    root BOOLEAN NOT NULL DEFAULT 0,
    permissions TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER IF NOT EXISTS update_users_timestamp
    AFTER UPDATE
    ON users
    FOR EACH ROW
BEGIN
    UPDATE users
    SET updated_at = CURRENT_TIMESTAMP
    WHERE id = OLD.id;
END;

-- groups table
CREATE TABLE IF NOT EXISTS groups(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE,
    permissions TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER IF NOT EXISTS update_groups_timestamp
    AFTER UPDATE
    ON groups
    FOR EACH ROW
BEGIN
    UPDATE groups
    SET updated_at = CURRENT_TIMESTAMP
    WHERE id = OLD.id;
END;

-- users_groups table
CREATE TABLE IF NOT EXISTS users_groups(
    user_id INTEGER NOT NULL REFERENCES users(id) ON UPDATE CASCADE ON DELETE CASCADE,
    group_id INTEGER NOT NULL REFERENCES groups(id) ON UPDATE CASCADE ON DELETE CASCADE,
    PRIMARY KEY (user_id, group_id)
);

-- namespaces table
CREATE TABLE IF NOT EXISTS namespaces(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id INTEGER NOT NULL REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    name TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, name)
);
CREATE TRIGGER IF NOT EXISTS update_namespaces_timestamp
    AFTER UPDATE
    ON namespaces
    FOR EACH ROW
BEGIN
    UPDATE namespaces
    SET updated_at = CURRENT_TIMESTAMP
    WHERE id = OLD.id;
END;

-- embeddings table
CREATE TABLE IF NOT EXISTS embeddings(
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    namespace_id INTEGER NOT NULL REFERENCES namespaces(id) ON DELETE CASCADE ON UPDATE CASCADE,
    content BLOB NOT NULL,
    content_hash TEXT NOT NULL,
    metadata BLOB DEFAULT NULL,
    metadata_hash TEXT NOT NULL,
    tombstone_flag BOOLEAN NOT NULL DEFAULT 0,
    created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TRIGGER IF NOT EXISTS update_embeddings_timestamp
    AFTER UPDATE
    ON embeddings
    FOR EACH ROW
BEGIN
    UPDATE embeddings
    SET updated_at = CURRENT_TIMESTAMP
    WHERE id = OLD.id;
END;

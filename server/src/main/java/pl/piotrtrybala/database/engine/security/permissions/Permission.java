package pl.piotrtrybala.database.engine.security.permissions;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum Permission {
    ALL("*"),

    COLLECTION_ALL("namespace.*"),
    COLLECTION_USE("namespace.use"),
    COLLECTION_CREATE("namespace.create"),
    COLLECTION_INSERT("namespace.insert"),
    COLLECTION_UPDATE("namespace.update"),
    COLLECTION_SELECT("namespace.select"),
    COLLECTION_SHOW("namespace.show"),
    COLLECTION_DELETE("namespace.delete"),

    USER_ALL("user.*"),
    USER_CREATE("user.create"),
    USER_EDIT("user.edit"),;

    private static final Map<String, Permission> PERMISSION_MAP;

    static {
        Map<String, Permission> map = new HashMap<>();
        for (Permission p : values()) {
            map.put(p.permission, p);
        }
        PERMISSION_MAP = Collections.unmodifiableMap(map);
    }

    private final String permission;
    private final String parent;

    Permission(String permission) {
        this.permission = permission;
        this.parent = permission.split("\\.")[0];
    }

    public String getPermission() {
        return permission;
    }

    public static Optional<Permission> from(String permission) {
        if (permission == null) {
            return Optional.empty();
        }
        return Optional.of(PERMISSION_MAP.get(permission));
    }


}

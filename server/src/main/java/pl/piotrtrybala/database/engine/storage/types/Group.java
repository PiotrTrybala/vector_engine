package pl.piotrtrybala.database.engine.storage.types;

import pl.piotrtrybala.database.engine.security.IPermissions;
import pl.piotrtrybala.database.engine.security.permissions.GroupedPermissions;
import pl.piotrtrybala.database.engine.security.permissions.Permission;

import java.sql.Timestamp;

public class Group {

    private int id;
    private String name;
    private final IPermissions<String, String> permissions;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public Group(String groupName) {
        this.name = groupName;
        this.permissions = new GroupedPermissions();
    }

    public Group(int id, String name, IPermissions<String, String> permissions, Timestamp createdAt, Timestamp updatedAt) {
        this.id = id;
        this.name = name;
        this.permissions = permissions;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void addPermission(Permission permission) {
        this.permissions.add(permission.getPermission());
    }

    public void removePermission(Permission permission) {
        this.permissions.remove(permission.getPermission());
    }

    @Override
    public String toString() {
        return "Group{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", permissions=" + permissions +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public IPermissions<String, String> getPermissions() {
        return permissions;
    }

    public int getId() {
        return id;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }
}

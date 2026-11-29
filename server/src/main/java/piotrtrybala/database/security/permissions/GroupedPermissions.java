package piotrtrybala.database.security.permissions;

import pl.piotrtrybala.database.security.IPermissions;
import pl.piotrtrybala.database.security.PermissionsException;
import pl.piotrtrybala.database.security.permissions.PermissionTree;

import java.util.List;

public class GroupedPermissions implements IPermissions<String, String> {

    private final PermissionTree tree;

    public GroupedPermissions() {
        this.tree = new PermissionTree();
    }

    public GroupedPermissions(String permissions) {
        this.tree = PermissionTree.parse(permissions);
    }

    @Override
    public IPermissions<String, String> parse(String permissions) throws PermissionsException {
        return new GroupedPermissions(permissions);
    }

    @Override
    public String save() throws PermissionsException {
        return tree.toString();
    }

    @Override
    public void add(String perm) {
        tree.add(perm);
    }

    @Override
    public void remove(String perm) {
        tree.remove(perm);
    }

    @Override
    public boolean has(String perm) {
        return tree.has(perm);
    }

    @Override
    public boolean hasAny(List<String> permissions) {
        for (String permission : permissions) {
            if (tree.has(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasAll(List<String> permissions) {
        return tree.hasAll(permissions);
    }

    @Override
    public boolean isRoot() {
        return false;
    }
}

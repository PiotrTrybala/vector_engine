package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.security.AuthException;
import pl.piotrtrybala.database.engine.security.IPermissions;
import pl.piotrtrybala.database.engine.security.permissions.Permission;

import java.util.ArrayList;
import java.util.List;

public class PermissionMiddleware implements Middleware<EngineContext> {

    private final List<String> permissions;

    public PermissionMiddleware(List<Permission> permissions) {
        this.permissions = new ArrayList<>();
        for (Permission permission : permissions) {
            this.permissions.add(permission.getPermission());
        }
    }

    @Override
    public boolean allow(EngineContext context) throws AuthException {
        IPermissions<String, String> userPermissions = null;
        if (context.getSession().getUser().getPermissions() != null) {
            userPermissions = context.getSession().getUser().getPermissions();
            return userPermissions.hasAll(permissions);
        }

        IPermissions<String, String> groupPermissions = null;
        if (context.getSession().getUser().getGroup().getPermissions() != null) {
            groupPermissions = context.getSession().getUser().getGroup().getPermissions();
            return groupPermissions.hasAll(permissions);
        }

        return context.getSession().getUser().isRoot();
    }

    @Override
    public boolean deny(EngineContext context) throws AuthException {
        return false;
    }

    @Override
    public String reason() {
        return "Not authorized";
    }
}

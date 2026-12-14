package pl.piotrtrybala;

import pl.piotrtrybala.database.Entrypoint;
import pl.piotrtrybala.database.security.AuthenticationManager;
import pl.piotrtrybala.database.security.permissions.Permission;
import pl.piotrtrybala.database.storage.types.Group;

public class Main {

    static void main() {
        Entrypoint.init();

//        Group group = AuthenticationManager.getInstance().createGroup("test");
//
//        group.addPermission(Permission.COLLECTION_CREATE);
//
//        group.

        Entrypoint.getInstance().run();
    }
}


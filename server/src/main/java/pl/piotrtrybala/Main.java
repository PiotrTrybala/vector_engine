package pl.piotrtrybala;

import pl.piotrtrybala.database.Entrypoint;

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


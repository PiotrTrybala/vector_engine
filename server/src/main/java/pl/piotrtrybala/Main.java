package pl.piotrtrybala;

import pl.piotrtrybala.database.Entrypoint;
import pl.piotrtrybala.database.EntrypointConfig;

public class Main {

    static void main() {
        Entrypoint.init(EntrypointConfig.DEFAULT_CONFIG_PATH);
        Entrypoint.getInstance().run();
    }
}


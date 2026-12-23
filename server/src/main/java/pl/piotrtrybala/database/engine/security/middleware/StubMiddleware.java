package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.security.AuthException;

public class StubMiddleware implements Middleware<EngineContext> {
    @Override
    public boolean allow(EngineContext context) throws AuthException {
        return true;
    }

    @Override
    public boolean deny(EngineContext context) throws AuthException {
        return false;
    }

    @Override
    public String reason() {
        return "Passed";
    }
}

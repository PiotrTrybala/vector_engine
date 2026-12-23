package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.security.AuthException;

public class AuthMiddleware implements Middleware<EngineContext> {
    @Override
    public boolean allow(EngineContext context) throws AuthException {
        return context.isAuthenticated();
    }

    @Override
    public boolean deny(EngineContext context) throws AuthException {
        return !context.isAuthenticated();
    }

    @Override
    public String reason() {
        return "User is not authenticated";
    }
}

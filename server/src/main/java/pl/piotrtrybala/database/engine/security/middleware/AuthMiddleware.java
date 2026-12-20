package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.security.AuthException;

public class AuthMiddleware implements Middleware<Context> {
    @Override
    public boolean allow(Context context) throws AuthException {
        return context.isAuthenticated();
    }

    @Override
    public boolean deny(Context context) throws AuthException {
        return !context.isAuthenticated();
    }

    @Override
    public String reason() {
        return "User is not authenticated";
    }
}

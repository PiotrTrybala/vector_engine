package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.security.AuthException;

public class StubMiddleware implements Middleware<Context> {
    @Override
    public boolean allow(Context context) throws AuthException {
        return true;
    }

    @Override
    public boolean deny(Context context) throws AuthException {
        return false;
    }

    @Override
    public String reason() {
        return "Passed";
    }
}

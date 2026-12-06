package pl.piotrtrybala.database.security.middleware;

import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.security.AuthException;

public class HandshakeMiddleware implements Middleware<Context>{
    @Override
    public boolean allow(Context context) throws AuthException {
        context.setHandshake(true);
        context.setQuery(false);
        return true;
    }

    @Override
    public boolean deny(Context context) throws AuthException {
        return false;
    }

    @Override
    public String reason() {
        return "";
    }
}

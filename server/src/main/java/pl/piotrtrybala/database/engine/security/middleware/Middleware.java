package pl.piotrtrybala.database.engine.security.middleware;

import pl.piotrtrybala.database.engine.security.AuthException;

public interface Middleware<C> {
    boolean allow(C context) throws AuthException;
    boolean deny(C context) throws AuthException;

    String reason();
}

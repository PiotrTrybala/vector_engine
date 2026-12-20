package pl.piotrtrybala.database.engine.executor.async.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.async.results.HandshakeResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.Status;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.StubMiddleware;

import java.util.List;

public class HandshakeCommandHandler implements CommandHandler{

    @Override
    public AsyncResult handle(Context context, Command command) {
        context.setHandshake(true);
        HandshakeResult result = new HandshakeResult();
        result.setStatus(Status.OK);
        return result;
    }

    @Override
    public void after(Context context) {

    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(new StubMiddleware());
    }
}

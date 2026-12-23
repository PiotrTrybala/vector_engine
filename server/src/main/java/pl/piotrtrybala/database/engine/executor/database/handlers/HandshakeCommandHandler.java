package pl.piotrtrybala.database.engine.executor.database.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.HandshakeResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.StubMiddleware;

import java.util.List;

public class HandshakeCommandHandler implements CommandHandler{

    @Override
    public Result handle(EngineContext context, Command command) {
        context.setHandshake(true);
        HandshakeResult result = new HandshakeResult();
        result.setStatus(Status.OK);
        return result;
    }

    @Override
    public void after(EngineContext context) {

    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(new StubMiddleware());
    }
}

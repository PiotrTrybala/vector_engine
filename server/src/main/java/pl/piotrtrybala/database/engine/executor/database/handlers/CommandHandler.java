package pl.piotrtrybala.database.engine.executor.database.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;

import java.util.List;

public interface CommandHandler {
    Result handle(EngineContext context, Command command);
    void after(EngineContext context);
    List<Middleware<EngineContext>> getMiddleware();
}

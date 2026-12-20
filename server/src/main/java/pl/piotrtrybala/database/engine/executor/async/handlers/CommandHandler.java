package pl.piotrtrybala.database.engine.executor.async.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;

import java.util.List;

public interface CommandHandler {
    AsyncResult handle(Context context, Command command);
    void after(Context context);
    List<Middleware<Context>> getMiddleware();
}

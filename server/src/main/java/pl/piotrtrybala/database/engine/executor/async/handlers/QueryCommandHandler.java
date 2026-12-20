package pl.piotrtrybala.database.engine.executor.async.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.async.results.QueryResult;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;

import java.util.List;

public class QueryCommandHandler implements CommandHandler{
    @Override
    public AsyncResult handle(Context context, Command command) {
        context.setQuery(true);
        return new QueryResult();
    }

    @Override
    public void after(Context context) {}

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(new AuthMiddleware());
    }
}

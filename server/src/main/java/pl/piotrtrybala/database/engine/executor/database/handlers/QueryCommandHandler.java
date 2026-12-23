package pl.piotrtrybala.database.engine.executor.database.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.QueryResult;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;

import java.util.List;

public class QueryCommandHandler implements CommandHandler{
    @Override
    public Result handle(EngineContext context, Command command) {
        context.setQuery(true);
        return new QueryResult();
    }

    @Override
    public void after(EngineContext context) {}

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(new AuthMiddleware());
    }
}

package pl.piotrtrybala.database.executor.async.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.AuthCommand;
import pl.piotrtrybala.database.command.types.QueryCommand;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.async.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.QueryResult;
import pl.piotrtrybala.database.security.AuthenticationManager;
import pl.piotrtrybala.database.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.session.Session;

import java.util.List;
import java.util.Optional;

public class QueryCommandHandler implements CommandHandler{
    @Override
    public AsyncResult handle(Context context, Command command) {
        context.setQuery(true);
        return new QueryResult();
    }

    @Override
    public void after(Context context) {

    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(new AuthMiddleware());
    }
}

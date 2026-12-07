package pl.piotrtrybala.database.executor.async.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.AuthCommand;
import pl.piotrtrybala.database.engine.Context;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.AuthResult;
import pl.piotrtrybala.database.executor.async.results.base.Error;
import pl.piotrtrybala.database.executor.async.results.base.Status;
import pl.piotrtrybala.database.security.AuthenticationManager;
import pl.piotrtrybala.database.security.middleware.Middleware;
import pl.piotrtrybala.database.security.middleware.StubMiddleware;
import pl.piotrtrybala.database.security.session.Session;

import java.util.List;

public class AuthCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(AuthCommandHandler.class.getName());

    @Override
    public AsyncResult handle(Context context, Command command) {
        if (!context.isHandshake()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_HANDSHAKE)
                    .error(Error.HANDSHAKE)
                    .build()::toCharArray;
        }

        AuthCommand authCommand = (AuthCommand) command;
        LOGGER.info("authenticating for user {} ", authCommand.getUsername());
        try {
            Session session = AuthenticationManager.getInstance().auth(authCommand.getUsername(), authCommand.getPassword());
            context.setSession(session);

            AuthResult result = new AuthResult();
            result.setUserId(session.getUser().getId());
            result.setUsername(session.getUser().getUsername());
            result.setSessionToken(session.getSessionToken());
            return result;
        } catch (Exception e) {
            LOGGER.error("failed to authenticate user: {}", e.getMessage());
            return ResultBuilder.newBuilder()
                    .status(Status.NO_HANDSHAKE)
                    .error(Error.HANDSHAKE)
                    .build()::toCharArray;
        }
    }

    @Override
    public void after(Context context) {
        context.setHandshake(false);
    }

    @Override
    public List<Middleware<Context>> getMiddleware() {
        return List.of(new StubMiddleware());
    }
}

package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.AuthCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.*;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.AuthResult;
import pl.piotrtrybala.database.engine.security.AuthenticationManager;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.StubMiddleware;
import pl.piotrtrybala.database.engine.security.session.Session;

import java.util.List;

public class AuthCommandHandler implements CommandHandler {

    private static final Logger LOGGER = LogManager.getLogger(AuthCommandHandler.class.getName());

    @Override
    public Result handle(EngineContext context, Command command) {
        if (context.getMode() == EngineContext.ContextMode.EXECUTION && !context.isHandshake()) {
            return new ErrorResult(Source.HANDSHAKE, Status.NO_HANDSHAKE, Error.HANDSHAKE);
        }

        AuthCommand authCommand = (AuthCommand) command;
        LOGGER.info("authenticating for user {} ", authCommand.getUsername());
        try {
            Session session = AuthenticationManager.getInstance().auth(
                    authCommand.getUsername(),
                    authCommand.getPassword()
            );
            context.setSession(session);

            AuthResult result = new AuthResult();
            result.setStatus(Status.OK);
            result.setUserId(session.getUser().getId());
            result.setUsername(session.getUser().getUsername());
            result.setSessionToken(session.getSessionToken());
            return result;
        } catch (Exception e) {
            LOGGER.error("failed to authenticate user: {}", e.getMessage());
            return new ErrorResult(Source.HANDSHAKE, Status.UNAUTHORIZED, Error.UNAUTHORIZED);
        }
    }

    @Override
    public void after(EngineContext context) {
        if (context.isHandshake()) {
            context.setHandshake(false);
        }
    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(new StubMiddleware());
    }
}

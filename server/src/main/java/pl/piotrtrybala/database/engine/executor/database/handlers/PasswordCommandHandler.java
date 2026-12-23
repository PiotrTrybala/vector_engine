package pl.piotrtrybala.database.engine.executor.database.handlers;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.types.PasswordCommand;
import pl.piotrtrybala.database.engine.EngineContext;
import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.PasswordResult;
import pl.piotrtrybala.database.engine.executor.database.results.ResultBuilder;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.security.AuthenticationManager;
import pl.piotrtrybala.database.engine.security.middleware.AuthMiddleware;
import pl.piotrtrybala.database.engine.security.middleware.Middleware;
import pl.piotrtrybala.database.engine.security.middleware.PermissionMiddleware;
import pl.piotrtrybala.database.engine.security.permissions.Permission;
import pl.piotrtrybala.database.engine.storage.RepositoryException;

import java.util.List;

public class PasswordCommandHandler implements CommandHandler{

    private static final Logger LOGGER = LogManager.getLogger(PasswordCommandHandler.class.getName());

    @Override
    public Result handle(EngineContext context, Command command) {

        if (!context.isQuery()) {
            return ResultBuilder.newBuilder()
                    .status(Status.NO_QUERY)
                    .error(Error.QUERY)
                    .build()::toCharArray;
        }

        PasswordCommand passwordCommand = (PasswordCommand) command;

        try {
            LOGGER.info("changing password for {}", context.getSession().getUser().getUsername());
            AuthenticationManager.getInstance().updatePassword(
                    context.getSession().getUser(),
                    passwordCommand.getPassword()
            );
        } catch(RepositoryException e) {
            LOGGER.error("Could not change user password: {}", e.getMessage());
            return ("Could not change password: " + e.getMessage())::toCharArray;
        }

        return new PasswordResult();
    }

    @Override
    public void after(EngineContext context) {
        context.setQuery(false);
    }

    @Override
    public List<Middleware<EngineContext>> getMiddleware() {
        return List.of(new AuthMiddleware(), new PermissionMiddleware(List.of(Permission.USER_EDIT)));
    }
}

package pl.piotrtrybala.database.command;

import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.types.*;

import java.nio.ByteBuffer;

public interface Command {
    CommandType getCommandType();
    boolean isMutating();

    byte[] serialize();

    static Command deserialize(byte[] bytes) {

        CommandType commandType = CommandUtils.readCommandType(ByteBuffer.wrap(bytes));
        switch(commandType) {
            case AUTH -> {
                return AuthCommand.deserialize(bytes);
            }
            case SELECT -> {
                return SelectCommand.deserialize(bytes);
            }
            case INSERT -> {
                return InsertCommand.deserialize(bytes);
            }
            case CREATE_COLLECTION -> {
                return CreateCommand.deserialize(bytes);
            }
            case USE_COLLECTION -> {
                return UseCommand.deserialize(bytes);
            }
            case UPDATE -> {
                return UpdateCommand.deserialize(bytes);
            }
            case SHOW -> {
                return ShowCommand.deserialize(bytes);
            }
            case PASSWORD -> {
                return PasswordCommand.deserialize(bytes);
            }
            case QUERY -> {
                return QueryCommand.deserialize(bytes);
            }
        }
        return HandshakeCommand.deserialize(bytes);
    }
}

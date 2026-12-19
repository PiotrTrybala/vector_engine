package pl.piotrtrybala.database.command;

import pl.piotrtrybala.database.command.enums.CommandType;

public interface Command {
    CommandType getCommandType();
    boolean isMutating();

    byte[] serialize();
    Command deserialize(byte[] bytes);
}

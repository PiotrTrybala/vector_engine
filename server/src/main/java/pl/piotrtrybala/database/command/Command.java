package pl.piotrtrybala.database.command;

import pl.piotrtrybala.database.command.enums.CommandType;

public interface Command {
    CommandType getCommandType();

    byte[] serialize();
    Command deserialize(byte[] bytes);
}

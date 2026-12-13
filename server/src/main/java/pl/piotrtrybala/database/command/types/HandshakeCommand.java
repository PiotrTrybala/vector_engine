package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class HandshakeCommand implements Command {


    public HandshakeCommand(List<Token> tokens) {}

    @Override
    public String toString() {
        return "HandshakeCommand{}";
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.HANDSHAKE;
    }
}

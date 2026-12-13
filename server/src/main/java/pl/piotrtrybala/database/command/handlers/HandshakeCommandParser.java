package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.CommandParser;
import pl.piotrtrybala.database.command.types.HandshakeCommand;

public class HandshakeCommandParser implements CommandParser {
    @Override
    public boolean canParse(String command) throws CommandException {
        return CommandClassifier.isHandshakeCommand(command);
    }

    @Override
    public Command parse(String command) {
        return new HandshakeCommand();
    }
}

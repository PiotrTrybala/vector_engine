package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.types.QueryCommand;

public class QueryCommandHandler implements CommandParser{
    @Override
    public boolean canParse(String command) throws CommandException {
        return CommandClassifier.isQueryCommand(command);
    }

    @Override
    public Command parse(String command) throws CommandException {
        return new QueryCommand(command);
    }
}

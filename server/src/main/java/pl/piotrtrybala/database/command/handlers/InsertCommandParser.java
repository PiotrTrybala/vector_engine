package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifierImpl;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.types.InsertCommand;

public class InsertCommandParser implements CommandParser {
    @Override
    public boolean canParse(String command) throws CommandException {
        return CommandClassifierImpl.isInsertCommand(command);
    }

    @Override
    public Command parse(String command) throws CommandException {
        return new InsertCommand(command);
    }
}

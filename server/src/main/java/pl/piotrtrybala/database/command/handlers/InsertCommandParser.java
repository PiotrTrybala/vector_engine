package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.CommandClassifierImpl;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.types.InsertCommand;

import java.util.List;

public class InsertCommandParser implements CommandParser {
    @Override
    public boolean canParse(String command) throws CommandException {
        return CommandClassifierImpl.isInsertCommand(command);
    }

    @Override
    public Command parse(String command) throws CommandException {
        return new InsertCommand(command);
    }

    @Override
    public boolean canParse(List<Token> tokens) throws CommandException {
        return CommandClassifier.getInstance().isInsertCommand(tokens);
    }

    @Override
    public Command parse(List<Token> tokens) throws CommandException {
        return new InsertCommand(tokens);
    }
}

package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.CommandClassifierImpl;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.types.PasswordCommand;

import java.util.List;

public class PasswordCommandParser implements CommandParser {

    @Override
    public boolean canParse(List<Token> tokens) throws CommandException {
        return CommandClassifier.getInstance().isPasswordCommand(tokens);
    }

    @Override
    public Command parse(List<Token> tokens) throws CommandException {
        return new PasswordCommand(tokens);
    }
}

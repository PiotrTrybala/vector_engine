package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.CommandClassifierImpl;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.types.AuthCommand;

import java.util.List;

public class AuthCommandParser implements CommandParser {

    @Override
    public boolean canParse(List<Token> tokens) throws CommandException {
        return CommandClassifier.getInstance().isAuthCommand(tokens);
    }

    @Override
    public Command parse(List<Token> tokens) {
        return new AuthCommand(tokens);
    }
}

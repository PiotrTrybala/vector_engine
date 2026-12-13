package pl.piotrtrybala.database.command.handlers;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public interface CommandParser {
    boolean canParse(List<Token> tokens) throws CommandException;
    Command parse(List<Token> tokens) throws CommandException;
}

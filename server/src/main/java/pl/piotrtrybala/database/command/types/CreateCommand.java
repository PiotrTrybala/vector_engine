package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class CreateCommand implements Command {

    private final String name;

    public CreateCommand(List<Token> tokens) {
        this.name = tokens.getLast().getToken();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "CreateCommand{" +
                "name='" + name + '\'' +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.CREATE_COLLECTION;
    }
}

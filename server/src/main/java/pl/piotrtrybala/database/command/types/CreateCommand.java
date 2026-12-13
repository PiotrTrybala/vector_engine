package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.util.List;

public class CreateCommand implements Command {

    private final String name;

    public CreateCommand(String command) {
        List<String> parts = CommandUtils.preprocess(command);

        this.name = parts.getLast().trim();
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

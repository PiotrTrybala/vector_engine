package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.util.List;

public class UseCommand implements Command {

    private final String collectionName;

    public UseCommand(String command) {
        List<String> tokens = CommandUtils.preprocess(command);
        this.collectionName = tokens.getLast().trim();
    }

    public String getCollectionName() {
        return collectionName;
    }

    @Override
    public String toString() {
        return "UseCommand{" +
                "collectionName='" + collectionName + '\'' +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.USE_COLLECTION;
    }
}

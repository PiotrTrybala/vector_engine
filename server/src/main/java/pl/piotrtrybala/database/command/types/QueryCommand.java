package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.util.List;

public class QueryCommand implements Command {

    public QueryCommand(String command) {}

    @Override
    public CommandType getQueryType() {
        return CommandType.QUERY;
    }
}

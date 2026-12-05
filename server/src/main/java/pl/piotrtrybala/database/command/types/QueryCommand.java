package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;

import java.util.List;

public class QueryCommand implements Command {

    private final String sessionToken;

    public QueryCommand(String command) {
        List<String> tokens = CommandUtils.preprocess(command);
        this.sessionToken = tokens.getLast().trim();
    }

    public String getSessionToken() {
        return sessionToken;
    }

    @Override
    public CommandType getQueryType() {
        return CommandType.QUERY;
    }
}

package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class QueryCommand implements Command {

    private final String sessionToken;

    public QueryCommand(List<Token> tokens) {
        this.sessionToken = tokens.getLast().getToken().trim();
    }

    public String getSessionToken() {
        return sessionToken;
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.QUERY;
    }
}

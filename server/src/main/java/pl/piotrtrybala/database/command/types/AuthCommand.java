package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class AuthCommand implements Command {

    private final String username;
    private final String password;

    public AuthCommand(List<Token> tokens) {

        int USERNAME_INDEX = 1;
        this.username = tokens.get(USERNAME_INDEX).getToken();
        int PASSWORD_INDEX = 2;
        this.password = tokens.get(PASSWORD_INDEX).getToken();
    }

    public AuthCommand(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "AuthCommand{" +
                "username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.AUTH;
    }
}


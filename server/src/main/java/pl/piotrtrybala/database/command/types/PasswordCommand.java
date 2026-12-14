package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class PasswordCommand implements Command {

    private final String password;

    public PasswordCommand(List<Token> tokens) {

        this.password = tokens.get(1).getToken().trim();
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return "PasswordCommand{" +
                "password='" + password + '\'' +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.PASSWORD;
    }
}

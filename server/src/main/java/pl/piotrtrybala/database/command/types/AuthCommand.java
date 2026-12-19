package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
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

    @Override
    public boolean isMutating() {
        return false;
    }

    @Override
    public byte[] serialize() {
        byte[] userBytes = username.getBytes(StandardCharsets.UTF_8);
        byte[] passBytes = password.getBytes(StandardCharsets.UTF_8);

        int totalLength = Integer.BYTES +
                Integer.BYTES + userBytes.length +
                Integer.BYTES + passBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(userBytes.length);
        buffer.put(userBytes);
        buffer.putInt(passBytes.length);
        buffer.put(passBytes);
        return buffer.array();
    }

    @Override
    public Command deserialize(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("bytes must not be null");
        }

        ByteBuffer buffer = ByteBuffer.wrap(bytes);



        String parsedUser = CommandUtils.readString(buffer, "username");
        String parsedCommand = CommandUtils.readString(buffer, "password");
        return new AuthCommand(parsedUser, parsedCommand);
    }
}


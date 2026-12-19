package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class PasswordCommand implements Command {

    private final String password;

    public PasswordCommand(List<Token> tokens) {
        this.password = tokens.get(1).getToken().trim();
    }

    public PasswordCommand(String password) {
        this.password = password;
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

    @Override
    public boolean isMutating() {
        return true;
    }

    @Override
    public byte[] serialize() {
        byte[] passwordBytes = password.getBytes(StandardCharsets.UTF_8);
        int totalLength = Integer.BYTES
                + Integer.BYTES + passwordBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(passwordBytes.length);
        buffer.put(passwordBytes);
        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String parsedPassword = CommandUtils.readString(buffer, "password");

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in PasswordCommand payload: " + buffer.remaining()
            );
        }

        return new PasswordCommand(parsedPassword);
    }
}

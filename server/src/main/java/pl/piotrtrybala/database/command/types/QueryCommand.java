package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class QueryCommand implements Command {

    private final String sessionToken;

    public QueryCommand(List<Token> tokens) {
        this.sessionToken = tokens.getLast().getToken().trim();
    }

    public QueryCommand(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public String getSessionToken() {
        return sessionToken;
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.QUERY;
    }

    @Override
    public boolean isMutating() {
        return false;
    }

    @Override
    public byte[] serialize() {
        String tokenValue = sessionToken != null ? sessionToken : "";
        byte[] tokenBytes = tokenValue.getBytes(StandardCharsets.UTF_8);
        int totalLength = Integer.BYTES +
                Integer.BYTES + tokenBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(tokenBytes.length);
        buffer.put(tokenBytes);
        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String parsedSessionToken = CommandUtils.readString(buffer, "sessionToken");

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in QueryCommand payload: " + buffer.remaining()
            );
        }

        return new QueryCommand(parsedSessionToken);
    }
}

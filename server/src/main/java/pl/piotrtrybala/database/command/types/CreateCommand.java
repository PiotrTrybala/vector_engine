package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CreateCommand implements Command {

    private final String collectionName;

    public CreateCommand(List<Token> tokens) {
        this.collectionName = tokens.getLast().getToken();
    }

    public CreateCommand(String collectionName) {
        this.collectionName = collectionName;
    }

    public String getName() {
        return collectionName;
    }

    @Override
    public String toString() {
        return "CreateCommand{" +
                "collectionName='" + collectionName + '\'' +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.CREATE_COLLECTION;
    }

    @Override
    public boolean isMutating() {
        return true;
    }

    @Override
    public byte[] serialize() {
        byte[] collectionNameBytes = collectionName.getBytes(StandardCharsets.UTF_8);
        int totalLength = Integer.BYTES
                + Integer.BYTES + collectionNameBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(collectionNameBytes.length);
        buffer.put(collectionNameBytes);
        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("bytes must not be null");
        }
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String collectionName = CommandUtils.readString(buffer, "collectionName");
        return new CreateCommand(collectionName);
    }
}

package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class UseCommand implements Command {

    private final String collectionName;

    public UseCommand(List<Token> tokens) {
        this.collectionName = tokens.getLast().getToken().trim();
    }

    public UseCommand(String collectionName) {
        this.collectionName = collectionName;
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

    @Override
    public boolean isMutating() {
        return false;
    }

    @Override
    public byte[] serialize() {
        byte[] collectionBytes = collectionName.getBytes(StandardCharsets.UTF_8);
        int totalLength = Integer.BYTES
                + Integer.BYTES + collectionBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(collectionBytes.length);
        buffer.put(collectionBytes);
        return buffer.array();
    }


    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String parsedCollection = CommandUtils.readString(buffer, "collectionName");



        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in UseCommand payload: " + buffer.remaining()
            );
        }

        return new UseCommand(parsedCollection);
    }
}

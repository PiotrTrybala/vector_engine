package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.EmbeddingType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class InsertCommand implements Command {

    private final static int COLLECTION_NAME_INDEX = 2;
    private final static int TYPE_INDEX = 4;

    private final String collectionName;
    private final EmbeddingType type;
    private final byte[] data;

    public InsertCommand(List<Token> tokens) throws CommandException {
        this.collectionName = tokens.get(COLLECTION_NAME_INDEX).getToken().trim();
        this.type = EmbeddingType.valueOf(tokens.get(TYPE_INDEX).getToken().trim().toUpperCase());
        this.data = CommandUtils.parseEmbeddingData(tokens);
    }

    public InsertCommand(String collectionName, EmbeddingType type, byte[] data) {
        this.collectionName = collectionName;
        this.type = type;
        this.data = data;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public EmbeddingType getType() {
        return type;
    }

    public byte[] getData() {
        return data;
    }

    @Override
    public String toString() {
        return "InsertQuery{" +
                "collectionName='" + collectionName + '\'' +
                ", type=" + type +
                ", data=" + Arrays.toString(data) +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.INSERT;
    }

    @Override
    public boolean isMutating() {
        return true;
    }

    @Override
    public byte[] serialize() {
        byte[] collectionBytes = collectionName.getBytes(StandardCharsets.UTF_8);
        byte[] typeBytes = type.name().getBytes(StandardCharsets.UTF_8);
        byte[] payload = data != null ? data : new byte[0];

        int totalLength = Integer.BYTES
                + Integer.BYTES + collectionBytes.length
                + Integer.BYTES + typeBytes.length
                + Integer.BYTES + payload.length;

        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(collectionBytes.length);
        buffer.put(collectionBytes);
        buffer.putInt(typeBytes.length);
        buffer.put(typeBytes);
        buffer.putInt(payload.length);
        buffer.put(payload);
        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String parsedCollection = CommandUtils.readString(buffer, "collectionName");
        String parsedTypeName = CommandUtils.readString(buffer, "type");
        EmbeddingType parsedType = EmbeddingType.valueOf(parsedTypeName.trim().toUpperCase());

        if (buffer.remaining() < Integer.BYTES) {
            throw new IllegalArgumentException("Truncated length prefix for data");
        }
        int dataLength = buffer.getInt();
        if (dataLength < 0 || dataLength > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid byte length for data: " + dataLength);
        }
        byte[] parsedData = new byte[dataLength];
        buffer.get(parsedData);

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in InsertCommand payload: " + buffer.remaining()
            );
        }

        return new InsertCommand(parsedCollection, parsedType, parsedData);
    }
}

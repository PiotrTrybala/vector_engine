package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.Keyword;
import pl.piotrtrybala.database.command.enums.UpdateEntityType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class UpdateCommand implements Command {

    private static final byte TYPE_NULL = 0;
    private static final byte TYPE_STRING = 1;
    private static final byte TYPE_INT = 2;
    private static final byte TYPE_LONG = 3;
    private static final byte TYPE_DOUBLE = 4;
    private static final byte TYPE_BOOLEAN = 5;
    private static final byte TYPE_FLOAT_ARRAY = 6;

    private final UpdateEntityType type;

    private final String collectionName;

    private HashMap<String, Object> metadata = new HashMap<>();
    private byte[] data = null;

    private Expression where = null;

    public UpdateCommand(List<Token> tokens) throws CommandException {
        this.collectionName = tokens.get(1).getToken().trim();

        this.type = UpdateEntityType.valueOf(tokens.get(3).getToken().toUpperCase());

        if (this.type == UpdateEntityType.EMBEDDING) {
            this.data = CommandUtils.parseEmbeddingData(tokens);
        } else if (this.type == UpdateEntityType.METADATA){
            this.metadata = CommandUtils.parseMetadata(tokens);
        }

        this.where = Expression.parse(CommandUtils.skipUntilKeyword(tokens, Keyword.WHERE));
    }

    public UpdateCommand(UpdateEntityType type, String collectionName, HashMap<String, Object> metadata, byte[] data, Expression where) {
        this.type = type;
        this.collectionName = collectionName;
        this.metadata = metadata;
        this.data = data;
        this.where = where;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public UpdateEntityType getType() {
        return type;
    }

    public HashMap<String, Object> getMetadata() {
        return metadata;
    }

    public byte[] getData() {
        return data;
    }

    public Expression getWhere() {
        return where;
    }

    @Override
    public String toString() {
        return "UpdateCommand{" +
                "type=" + type +
                ", metadata=" + metadata +
                ", data=" + Arrays.toString(data) +
                ", where=" + where +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.UPDATE;
    }

    @Override
    public boolean isMutating() {
        return true;
    }

    @Override
    public byte[] serialize() {
        byte[] typeBytes = type.name().getBytes(StandardCharsets.UTF_8);
        byte[] collectionBytes = collectionName.getBytes(StandardCharsets.UTF_8);

        Map<String, Object> metaMap = metadata != null ? metadata : Map.of();
        byte[][] metaKeys = new byte[metaMap.size()][];
        byte[] metaValueTags = new byte[metaMap.size()];
        byte[][] metaValueBytes = new byte[metaMap.size()][];
        int metaTotalLength = Integer.BYTES;

        int i = 0;
        for (Map.Entry<String, Object> entry : metaMap.entrySet()) {
            byte[] keyBytes = entry.getKey().getBytes(StandardCharsets.UTF_8);
            metaKeys[i] = keyBytes;
            metaTotalLength += Integer.BYTES + keyBytes.length;

            EncodedValue encoded = encodeValue(entry.getValue());
            metaValueTags[i] = encoded.tag;
            metaValueBytes[i] = encoded.bytes;
            metaTotalLength += 1 + encoded.bytes.length;
            i++;
        }

        int dataSectionLength = 1 + (data != null ? Integer.BYTES + data.length : 0);

        byte[] whereBytes = null;
        int whereSectionLength = 1;
        if (where != null) {
            whereBytes = where.serialize();
            whereSectionLength += Integer.BYTES + whereBytes.length;
        }

        int totalLength = Integer.BYTES
                + (Integer.BYTES + typeBytes.length)
                + (Integer.BYTES + collectionBytes.length)
                + metaTotalLength
                + dataSectionLength
                + whereSectionLength;

        ByteBuffer buffer = ByteBuffer.allocate(totalLength);

        buffer.putInt(getCommandType().ordinal());

        buffer.putInt(typeBytes.length);
        buffer.put(typeBytes);

        buffer.putInt(collectionBytes.length);
        buffer.put(collectionBytes);

        buffer.putInt(metaKeys.length);
        for (int j = 0; j < metaKeys.length; j++) {
            buffer.putInt(metaKeys[j].length);
            buffer.put(metaKeys[j]);
            buffer.put(metaValueTags[j]);
            buffer.put(metaValueBytes[j]);
        }

        if (data == null) {
            buffer.put((byte) 0);
        } else {
            buffer.put((byte) 1);
            buffer.putInt(data.length);
            buffer.put(data);
        }

        if (whereBytes == null) {
            buffer.put((byte) 0);
        } else {
            buffer.put((byte) 1);
            buffer.putInt(whereBytes.length);
            buffer.put(whereBytes);
        }

        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        UpdateEntityType parsedType = UpdateEntityType.valueOf(
                CommandUtils.readString(buffer, "type").trim().toUpperCase()
        );
        String parsedCollection = CommandUtils.readString(buffer, "collectionName");

        if (buffer.remaining() < Integer.BYTES) {
            throw new IllegalArgumentException("Truncated metadata count for UpdateCommand");
        }
        int metaCount = buffer.getInt();
        if (metaCount < 0 || metaCount > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid metadata count: " + metaCount);
        }

        HashMap<String, Object> parsedMetadata = new HashMap<>(metaCount);
        for (int i = 0; i < metaCount; i++) {
            String key = CommandUtils.readString(buffer, "metadata[" + i + "].key");
            Object value = readTypedValue(buffer);
            parsedMetadata.put(key, value);
        }

        byte[] parsedData = readOptionalBytes(buffer, "data");

        byte[] whereBytes = readOptionalBytes(buffer, "where");
        Expression parsedWhere = whereBytes != null ? Expression.deserialize(whereBytes) : null;

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in UpdateCommand payload: " + buffer.remaining()
            );
        }

        return new UpdateCommand(parsedType, parsedCollection, parsedMetadata, parsedData, parsedWhere);
    }

    private record EncodedValue(byte tag, byte[] bytes) {}

    private static EncodedValue encodeValue(Object value) {
        if (value == null) {
            return new EncodedValue(TYPE_NULL, new byte[0]);
        }
        if (value instanceof String s) {
            byte[] raw = s.getBytes(StandardCharsets.UTF_8);
            ByteBuffer buf = ByteBuffer.allocate(Integer.BYTES + raw.length);
            buf.putInt(raw.length);
            buf.put(raw);
            return new EncodedValue(TYPE_STRING, buf.array());
        }
        if (value instanceof Integer i) {
            return new EncodedValue(TYPE_INT, ByteBuffer.allocate(Integer.BYTES).putInt(i).array());
        }
        if (value instanceof Long l) {
            return new EncodedValue(TYPE_LONG, ByteBuffer.allocate(Long.BYTES).putLong(l).array());
        }
        if (value instanceof Double d) {
            return new EncodedValue(TYPE_DOUBLE, ByteBuffer.allocate(Double.BYTES).putDouble(d).array());
        }
        if (value instanceof Boolean b) {
            return new EncodedValue(TYPE_BOOLEAN, new byte[]{(byte) (b ? 1 : 0)});
        }
        if (value instanceof float[] floats) {
            ByteBuffer buf = ByteBuffer.allocate(Integer.BYTES + floats.length * Float.BYTES);
            buf.putInt(floats.length);
            for (float f : floats) buf.putFloat(f);
            return new EncodedValue(TYPE_FLOAT_ARRAY, buf.array());
        }
        throw new IllegalArgumentException("Unsupported metadata value type: " + value.getClass().getName());
    }

    private static Object readTypedValue(ByteBuffer buffer) {
        if (!buffer.hasRemaining()) {
            throw new IllegalArgumentException("Truncated metadata value type tag");
        }
        byte tag = buffer.get();
        return switch (tag) {
            case TYPE_NULL -> null;
            case TYPE_STRING -> CommandUtils.readString(buffer, "metadata.value");
            case TYPE_INT -> {
                requireRemaining(buffer, Integer.BYTES, "metadata int value");
                yield buffer.getInt();
            }
            case TYPE_LONG -> {
                requireRemaining(buffer, Long.BYTES, "metadata long value");
                yield buffer.getLong();
            }
            case TYPE_DOUBLE -> {
                requireRemaining(buffer, Double.BYTES, "metadata double value");
                yield buffer.getDouble();
            }
            case TYPE_BOOLEAN -> {
                requireRemaining(buffer, 1, "metadata boolean value");
                yield buffer.get() != 0;
            }
            case TYPE_FLOAT_ARRAY -> {
                requireRemaining(buffer, Integer.BYTES, "float array length");
                int length = buffer.getInt();
                if (length < 0 || length > buffer.remaining() / Float.BYTES) {
                    throw new IllegalArgumentException("Invalid float array length: " + length);
                }
                float[] floats = new float[length];
                for (int i = 0; i < length; i++) floats[i] = buffer.getFloat();
                yield floats;
            }
            default -> throw new IllegalArgumentException("Unknown metadata value type tag: " + tag);
        };
    }

    private static byte[] readOptionalBytes(ByteBuffer buffer, String fieldName) {
        if (!buffer.hasRemaining()) {
            throw new IllegalArgumentException("Truncated presence flag for " + fieldName);
        }
        byte flag = buffer.get();
        if (flag == 0) {
            return null;
        }
        if (flag != 1) {
            throw new IllegalArgumentException("Invalid presence flag for " + fieldName + ": " + flag);
        }
        if (buffer.remaining() < Integer.BYTES) {
            throw new IllegalArgumentException("Truncated length prefix for " + fieldName);
        }
        int length = buffer.getInt();
        if (length < 0 || length > buffer.remaining()) {
            throw new IllegalArgumentException("Invalid byte length for " + fieldName + ": " + length);
        }
        byte[] result = new byte[length];
        buffer.get(result);
        return result;
    }

    private static void requireRemaining(ByteBuffer buffer, int needed, String fieldName) {
        if (buffer.remaining() < needed) {
            throw new IllegalArgumentException("Truncated " + fieldName);
        }
    }
}

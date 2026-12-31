package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.SelectType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SelectCommand implements Command {

    private final SelectType type;
    private final List<String> metadata;
    private final String namespaceName;
    private Expression where = null;
    private final int limit;
    private final int offset;

    public SelectCommand(List<Token> tokens) throws CommandException {
        this.type = CommandUtils.parseSelectType(tokens);
        if (this.type == SelectType.METADATA) {
            this.metadata = CommandUtils.parseMetadataKeys(tokens);
        } else {
            this.metadata = new ArrayList<>();
        }
        this.namespaceName = CommandUtils.parseNamespaceName(tokens);
        this.where = Expression.parse(CommandUtils.retrieveExpressionTokens(tokens));
        this.limit = CommandUtils.parseLimit(tokens);
        this.offset = CommandUtils.parseOffset(tokens);
    }

    public SelectCommand(SelectType type, List<String> metadata, String namespaceName, Expression where, int limit, int offset) {
        this.type = type;
        this.metadata = metadata;
        this.namespaceName = namespaceName;
        this.where = where;
        this.limit = limit;
        this.offset = offset;
    }

    public SelectType getType() {
        return type;
    }

    public List<String> getMetadata() {
        return metadata;
    }

    public String getNamespaceName() {
        return namespaceName;
    }

    public Expression getWhere() {
        return where;
    }

    public int getLimit() {
        return limit;
    }

    public int getOffset() {
        return offset;
    }

    @Override
    public String toString() {
        return "SelectCommand{" +
                "type=" + type +
                ", metadata=" + metadata +
                ", collectionName='" + namespaceName + '\'' +
                ", where=" + where +
                ", limit=" + limit +
                ", offset=" + offset +
                '}';
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.SELECT;
    }

    @Override
    public boolean isMutating() {
        return false;
    }

    @Override
    public byte[] serialize() {
        byte[] typeBytes = type.name().getBytes(StandardCharsets.UTF_8);
        List<String> metaList = metadata != null ? metadata : List.of();
        byte[][] metaBytes = new byte[metaList.size()][];
        int metaTotalLength = Integer.BYTES;
        for (int i = 0; i < metaList.size(); i++) {
            byte[] entry = metaList.get(i).getBytes(StandardCharsets.UTF_8);
            metaBytes[i] = entry;
            metaTotalLength += Integer.BYTES + entry.length;
        }

        byte[] collectionBytes = namespaceName.getBytes(StandardCharsets.UTF_8);

        byte[] whereBytes = null;
        int whereSectionLength = 1; // presence flag: 0 = null, 1 = present
        if (where != null) {
            whereBytes = where.serialize(); // or Expression codec helper
            whereSectionLength += Integer.BYTES + whereBytes.length;
        }

        int totalLength = Integer.BYTES
                + (Integer.BYTES + typeBytes.length)
                + metaTotalLength
                + (Integer.BYTES + collectionBytes.length)
                + whereSectionLength
                + Integer.BYTES // limit
                + Integer.BYTES; // offset

        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(typeBytes.length);
        buffer.put(typeBytes);

        buffer.putInt(metaBytes.length);
        for (byte[] entry : metaBytes) {
            buffer.putInt(entry.length);
            buffer.put(entry);
        }

        buffer.putInt(collectionBytes.length);
        buffer.put(collectionBytes);

        if (whereBytes == null) {
            buffer.put((byte) 0);
        } else {
            buffer.put((byte) 1);
            buffer.putInt(whereBytes.length);
            buffer.put(whereBytes);
        }

        buffer.putInt(limit);
        buffer.putInt(offset);

        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);

        if (buffer.remaining() < Integer.BYTES
                || buffer.getInt() != CommandType.SELECT.ordinal()) {
            throw new IllegalArgumentException("Not a SelectCommand payload");
        }

        SelectType type = SelectType.valueOf(CommandUtils.readString(buffer, "type"));

        int metaCount = readLength(buffer, "metadata count");
        List<String> metadata = new ArrayList<>(metaCount);
        for (int i = 0; i < metaCount; i++) {
            metadata.add(CommandUtils.readString(buffer, "metadata[" + i + "]"));
        }

        String namespaceName = CommandUtils.readString(buffer, "namespaceName");

        Expression where = null;
        byte flag = buffer.get();
        if (flag == 1) {
            byte[] whereBytes = new byte[readLength(buffer, "where")];
            buffer.get(whereBytes);
            where = Expression.deserialize(whereBytes);
        } else if (flag != 0) {
            throw new IllegalArgumentException("Invalid WHERE presence flag: " + flag);
        }

        int limit = buffer.getInt();
        int offset = buffer.getInt();
        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException("Trailing bytes: " + buffer.remaining());
        }

        return new SelectCommand(type, metadata, namespaceName, where, limit, offset);
    }

    private static int readLength(ByteBuffer buffer, String fieldName) {
        if (buffer.remaining() < Integer.BYTES) {
            throw new IllegalArgumentException("Truncated SelectCommand: missing length for " + fieldName);
        }
        int length = buffer.getInt();
        if (length < 0 || length > buffer.remaining()) {
            throw new IllegalArgumentException(
                    "Invalid length " + length + " for " + fieldName + " (remaining=" + buffer.remaining() + ")"
            );
        }
        return length;
    }
}

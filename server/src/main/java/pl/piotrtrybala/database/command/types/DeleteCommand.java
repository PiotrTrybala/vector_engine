package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.DeleteEntityType;
import pl.piotrtrybala.database.command.enums.Keyword;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class DeleteCommand implements Command {

    private static final byte TYPE_NULL = 0;
    private static final byte TYPE_STRING = 1;
    private static final byte TYPE_INT = 2;
    private static final byte TYPE_LONG = 3;
    private static final byte TYPE_DOUBLE = 4;
    private static final byte TYPE_BOOLEAN = 5;
    private static final byte TYPE_FLOAT_ARRAY = 6;

    private final DeleteEntityType type;
    private final String namespaceName;
    private final Expression where;

    public DeleteCommand(List<Token> tokens) throws CommandException {
        this.type = DeleteEntityType.valueOf(tokens.get(1).getToken().toUpperCase());
        this.namespaceName = tokens.get(3).getToken().trim();
        this.where = Expression.parse(CommandUtils.skipUntilKeyword(tokens, Keyword.WHERE));
    }

    public DeleteCommand(DeleteEntityType type, String namespaceName, Expression where) {
        this.type = type;
        this.namespaceName = namespaceName;
        this.where = where;
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.DELETE;
    }

    @Override
    public boolean isMutating() {
        return true;
    }

    @Override
    public byte[] serialize() {
        byte[] typeBytes = type.name().getBytes(StandardCharsets.UTF_8);
        String safeNamespace = namespaceName != null ? namespaceName : "";
        byte[] namespaceBytes = safeNamespace.getBytes(StandardCharsets.UTF_8);

        byte[] whereBytes = null;
        int whereSectionLength = 1;
        if (where != null) {
            whereBytes = where.serialize();
            whereSectionLength += Integer.BYTES + whereBytes.length;
        }

        int totalLength = Integer.BYTES
                + (Integer.BYTES + typeBytes.length)
                + (Integer.BYTES + namespaceBytes.length)
                + whereSectionLength;

        ByteBuffer buffer = ByteBuffer.allocate(totalLength);

        buffer.putInt(getCommandType().ordinal());

        buffer.putInt(typeBytes.length);
        buffer.put(typeBytes);

        buffer.putInt(namespaceBytes.length);
        buffer.put(namespaceBytes);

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

        DeleteEntityType parsedType = DeleteEntityType.valueOf(
                CommandUtils.readString(buffer, "type").trim().toUpperCase()
        );
        String parsedNamespace = CommandUtils.readString(buffer, "namespaceName");

        byte[] whereBytes = readOptionalBytes(buffer, "where");
        Expression parsedWhere = whereBytes != null ? Expression.deserialize(whereBytes) : null;

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in DeleteCommand payload: " + buffer.remaining()
            );
        }

        return new DeleteCommand(parsedType, parsedNamespace, parsedWhere);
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

    public DeleteEntityType getType() {
        return type;
    }

    public String getNamespaceName() {
        return namespaceName;
    }

    public Expression getWhere() {
        return where;
    }
}

package pl.piotrtrybala.database.command.expression;

import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.ConditionType;
import pl.piotrtrybala.database.command.enums.OperatorType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class Node {

    private static final byte NODE_NULL = 0;
    private static final byte NODE_LEAF = 1;
    private static final byte NODE_BRANCH = 2;

    private static final byte TYPE_NULL = 0;
    private static final byte TYPE_STRING = 1;
    private static final byte TYPE_INT = 2;
    private static final byte TYPE_LONG = 3;
    private static final byte TYPE_DOUBLE = 4;
    private static final byte TYPE_BOOLEAN = 5;
    private static final byte TYPE_FLOAT_ARRAY = 6;

    public byte[] serialize() {
        try {
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);
            writeNode(out, this);
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to serialize Node", e);
        }
    }

    public static Node deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Node node = readNode(buffer);
        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in Node payload: " + buffer.remaining()
            );
        }
        return node;
    }

    public static class Value {
        private final String key;
        private final OperatorType operator;
        private final Object value;

        public Value(String key, OperatorType operator, Object value) {
            this.key = key;
            this.operator = operator;
            this.value = value;
        }

        public String getKey() {
            return key;
        }

        public OperatorType getOperator() {
            return operator;
        }

        public Object getValue() {
            return value;
        }

        @Override
        public String toString() {
            return "Value{" +
                    "key='" + key + '\'' +
                    ", operator=" + operator +
                    ", value=" + value +
                    '}';
        }
    }


    private Node left;
    private ConditionType condition;
    private Node right;

    private Value value;

    public Node() {
    }

    public Node(Node left, ConditionType condition, Node right) {
        this.left = left;
        this.condition = condition;
        this.right = right;
        this.value = null;
    }

    public Node(Value value) {
        this.left = null;
        this.condition = ConditionType.NONE;
        this.right = null;
        this.value = value;
    }

    public Node getLeft() {
        return left;
    }

    public ConditionType getCondition() {
        return condition;
    }

    public Node getRight() {
        return right;
    }

    public Value getValue() {
        return value;
    }

    public boolean isLeaf() {
        return this.value != null;
    }

    @Override
    public String toString() {
        return "Node{" +
                "left=" + left +
                ", condition=" + condition +
                ", right=" + right +
                '}';
    }

    public static Node parse(List<Token> tokens) throws ExpressionException {

        List<List<Token>> segments = ExpressionUtils.splitExpression(tokens);

        Node node = new Node();
        if (segments.size() == 3) {
            node.left = Node.parse(segments.getFirst());
            node.condition = ConditionType.valueOf(segments.get(1).getFirst().getToken().toUpperCase());
            node.right = Node.parse(segments.getLast());
        } else if (segments.size() == 2 || segments.size() > 3) {
            throw new ExpressionException("invalid expression: too much segments");
        } else {
            List<Token> expression = segments.getFirst();
            if (expression.size() != 3) {
                throw new ExpressionException("invalid expression: " + String.join(" ", expression.stream().map(Token::getToken).toList()));
            }

            String key = expression.getFirst().getToken().trim();
            OperatorType operator = OperatorType.fromString(expression.get(1).getToken());
            Object value = ExpressionUtils.parseValue(expression.getLast().getToken());

            node.value = new Value(key, operator, value);
        }
        return node;
    }

    public Object getValue(String key) {

        if (this.isLeaf()) {
            if (this.value.getKey() != null && this.value.getKey().equals(key)) {
                return this.value.getValue();
            }
        }
        if (this.left != null) {
            return this.left.getValue(key);
        }
        if (this.right != null) {
            return this.right.getValue(key);
        }

        return null;
    }

    static void writeNode(DataOutputStream out, Node node) throws IOException {
        if (node == null) {
            out.writeByte(NODE_NULL);
            return;
        }

        if (node.isLeaf()) {
            out.writeByte(NODE_LEAF);
            Value v = node.getValue();
            writeString(out, v.getKey());
            writeString(out, v.getOperator() != null ? v.getOperator().name() : "");
            writeTypedValue(out, v.getValue());
        } else {
            out.writeByte(NODE_BRANCH);
            ConditionType cond = node.getCondition() != null ? node.getCondition() : ConditionType.NONE;
            writeString(out, cond.name());
            writeNode(out, node.getLeft());
            writeNode(out, node.getRight());
        }
    }

    static Node readNode(ByteBuffer buffer) {
        if (!buffer.hasRemaining()) {
            throw new IllegalArgumentException("Truncated Node tag");
        }
        byte tag = buffer.get();
        return switch (tag) {
            case NODE_NULL -> null;
            case NODE_LEAF -> {
                String key = CommandUtils.readString(buffer, "key");
                String opName = CommandUtils.readString(buffer, "operator");
                OperatorType operator = opName.isEmpty() ? null : OperatorType.valueOf(opName);
                Object val = readTypedValue(buffer);
                yield new Node(new Value(key, operator, val));
            }
            case NODE_BRANCH -> {
                String condName = CommandUtils.readString(buffer, "condition");
                ConditionType condition = condName.isEmpty()
                        ? ConditionType.NONE
                        : ConditionType.valueOf(condName);
                Node left = readNode(buffer);
                Node right = readNode(buffer);
                yield new Node(left, condition, right);
            }
            default -> throw new IllegalArgumentException("Unknown Node tag: " + tag);
        };
    }

    private static void writeTypedValue(DataOutputStream out, Object val) throws IOException {
        if (val == null) {
            out.writeByte(TYPE_NULL);
        } else if (val instanceof String s) {
            out.writeByte(TYPE_STRING);
            writeString(out, s);
        } else if (val instanceof Integer i) {
            out.writeByte(TYPE_INT);
            out.writeInt(i);
        } else if (val instanceof Long l) {
            out.writeByte(TYPE_LONG);
            out.writeLong(l);
        } else if (val instanceof Double d) {
            out.writeByte(TYPE_DOUBLE);
            out.writeDouble(d);
        } else if (val instanceof Boolean b) {
            out.writeByte(TYPE_BOOLEAN);
            out.writeBoolean(b);
        } else if (val instanceof float[] floats) {
            out.writeByte(TYPE_FLOAT_ARRAY);
            out.writeInt(floats.length);
            for (float f : floats) out.writeFloat(f);
        } else {
            throw new IllegalArgumentException("Unsupported Value type: " + val.getClass().getName());
        }
    }

    private static Object readTypedValue(ByteBuffer buffer) {
        if (!buffer.hasRemaining()) {
            throw new IllegalArgumentException("Truncated Value type tag");
        }
        byte typeTag = buffer.get();
        return switch (typeTag) {
            case TYPE_NULL -> null;
            case TYPE_STRING -> CommandUtils.readString(buffer, "value");
            case TYPE_INT -> {
                requireRemaining(buffer, Integer.BYTES, "int value");
                yield buffer.getInt();
            }
            case TYPE_LONG -> {
                requireRemaining(buffer, Long.BYTES, "long value");
                yield buffer.getLong();
            }
            case TYPE_DOUBLE -> {
                requireRemaining(buffer, Double.BYTES, "double value");
                yield buffer.getDouble();
            }
            case TYPE_BOOLEAN -> {
                requireRemaining(buffer, 1, "boolean value");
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
            default -> throw new IllegalArgumentException("Unknown Value type tag: " + typeTag);
        };
    }

    private static void writeString(DataOutputStream out, String s) throws IOException {
        byte[] bytes = (s != null ? s : "").getBytes(StandardCharsets.UTF_8);
        out.writeInt(bytes.length);
        out.write(bytes);
    }

    private static void requireRemaining(ByteBuffer buffer, int needed, String field) {
        if (buffer.remaining() < needed) {
            throw new IllegalArgumentException("Truncated " + field);
        }
    }
}

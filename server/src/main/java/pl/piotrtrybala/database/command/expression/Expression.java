package pl.piotrtrybala.database.command.expression;

import pl.piotrtrybala.database.command.tokenizer.Token;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Objects;

public class Expression {

    private Node root;

    public Expression() {}

    public Expression(Node root) {
        this.root = root;
    }

    public Node getRoot() {
        return root;
    }

    public static Expression parse(List<Token> tokens) throws ExpressionException {
        if (tokens.isEmpty()) {
            return null;
        }
        Expression expression = new Expression();
        expression.root = Node.parse(tokens);
        return expression;
    }

    public Object getValue(String key) {
        return this.root.getValue(key);
    }

    public byte[] serialize() {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);
            Node.writeNode(out, this.root);
            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to serialize Expression", e);
        }
    }

    public static Expression deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        Node root = Node.readNode(buffer);
        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in Expression payload: " + buffer.remaining()
            );
        }
        return new Expression(root);
    }
}

package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.UseTarget;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public class ShowCommand implements Command {

    private final UseTarget useTarget;

    public ShowCommand(List<Token> tokens) {
        this.useTarget = UseTarget.valueOf(tokens.getLast().getToken());
    }

    public ShowCommand(UseTarget useTarget) {
        this.useTarget = useTarget;
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.SHOW;
    }

    @Override
    public boolean isMutating() {
        return false;
    }

    @Override
    public byte[] serialize() {
        byte[] targetBytes = useTarget.name().getBytes(StandardCharsets.UTF_8);
        int totalLength = Integer.BYTES
                + Integer.BYTES + targetBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(totalLength);
        buffer.putInt(getCommandType().ordinal());
        buffer.putInt(targetBytes.length);
        buffer.put(targetBytes);
        return buffer.array();
    }

    public static Command deserialize(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");

        ByteBuffer buffer = ByteBuffer.wrap(bytes);
        String parsedTargetName = CommandUtils.readString(buffer, "useTarget");
        UseTarget parsedTarget = UseTarget.valueOf(parsedTargetName.trim().toUpperCase());

        if (buffer.hasRemaining()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing bytes in ShowCommand payload: " + buffer.remaining()
            );
        }

        return new ShowCommand(parsedTarget);
    }

    public UseTarget getUseTarget() {
        return useTarget;
    }
}

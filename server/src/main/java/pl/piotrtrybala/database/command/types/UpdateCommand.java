package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.Keyword;
import pl.piotrtrybala.database.command.enums.UpdateEntityType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class UpdateCommand implements Command {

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
}

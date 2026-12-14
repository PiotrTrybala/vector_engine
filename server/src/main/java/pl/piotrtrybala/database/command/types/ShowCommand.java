package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.UseTarget;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class ShowCommand implements Command {

    private final UseTarget useTarget;

    public ShowCommand(List<Token> tokens) {
        this.useTarget = UseTarget.valueOf(tokens.getLast().getToken());
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.SHOW;
    }

    public UseTarget getUseTarget() {
        return useTarget;
    }
}

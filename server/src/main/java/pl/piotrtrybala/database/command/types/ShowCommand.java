package pl.piotrtrybala.database.command.types;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandUtils;
import pl.piotrtrybala.database.command.enums.CommandType;
import pl.piotrtrybala.database.command.enums.UseTarget;

import java.util.List;

public class ShowCommand implements Command {

    private final UseTarget useTarget;

    public ShowCommand(String command) {
        List<String> parts = CommandUtils.preprocess(command);
        this.useTarget = UseTarget.valueOf(parts.getLast());
    }

    @Override
    public CommandType getCommandType() {
        return CommandType.SHOW;
    }

    public UseTarget getUseTarget() {
        return useTarget;
    }
}

package pl.piotrtrybala.database.engine.executor.database;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.EngineContext;

public class Payload {

    private final EngineContext context;
    private final Command command;
    private int sequence;

    public Payload(EngineContext context, Command command) {
        this.context = context;
        this.command = command;
    }

    public Payload(EngineContext context, Command command, int sequence) {
        this.context = context;
        this.command = command;
        this.sequence = sequence;
    }

    public EngineContext getContext() {
        return context;
    }

    public Command getCommand() {
        return command;
    }

    public int getSequence() {
        return sequence;
    }
}

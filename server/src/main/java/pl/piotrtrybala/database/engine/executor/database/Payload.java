package pl.piotrtrybala.database.engine.executor.database;

import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.engine.EngineContext;

public class Payload {

    private final EngineContext context;
    private final Command command;
    private long sequence = -1;

    public Payload(EngineContext context, Command command) {
        this.context = context;
        this.command = command;
    }

    public Payload(EngineContext context, Command command, long sequence) {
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

    public long getSequence() {
        return sequence;
    }
}

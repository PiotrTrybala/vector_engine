package pl.piotrtrybala.database.command;

import pl.piotrtrybala.database.command.handlers.*;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;

import java.nio.CharBuffer;
import java.util.ArrayList;
import java.util.List;

public class CommandParser implements Parser<Command> {

    private final List<pl.piotrtrybala.database.command.handlers.CommandParser> parsers;

    private final Tokenizer tokenizer;

    public CommandParser() {
        this.tokenizer = new Tokenizer();
        this.parsers = List.of(
                new AuthCommandParser(),
                new CreateCommandParser(),
                new HandshakeCommandParser(),
                new InsertCommandParser(),
                new SelectCommandParser(),
                new ShowCommandParser(),
                new UpdateCommandParser(),
                new UseCommandParser(),
                new PasswordCommandParser(),
                new QueryCommandParser(),
                new DeleteCommandParser()
        );
    }

    private List<String> makeLines(char[] data) {
                StringBuilder builder = new StringBuilder();
        List<String> queries = new ArrayList<>();

        CharBuffer buffer = CharBuffer.wrap(data);
        while (buffer.hasRemaining()) {
            char c = buffer.get();
            if (c == '\n') continue;
            if (c == ';') {
                queries.add(builder.toString());
                builder.setLength(0);
            } else {
                builder.append(c);
            }
        }
        return queries;
    }

    @Override
    public List<Command> parse(char[] data) throws CommandException {
        List<Command> cmds = new ArrayList<>();

        List<String> rawCmds = this.makeLines(data);
        if (rawCmds.isEmpty()) {
            throw new CommandException("invalid command data: " + new String(data));
        }

        for (String rawCmd : rawCmds) {
            boolean matchedCmdHandler = false;
            List<Token> tokens = tokenizer.tokenize(rawCmd);
            for (pl.piotrtrybala.database.command.handlers.CommandParser parser : parsers) {
                if (parser.canParse(tokens)) {
                    cmds.add(parser.parse(tokens));
                    matchedCmdHandler = true;
                    break;
                }
            }
            if (!matchedCmdHandler) {
                throw new CommandException("unknown command: " + rawCmd);
            }
        }

        return cmds;
    }
}

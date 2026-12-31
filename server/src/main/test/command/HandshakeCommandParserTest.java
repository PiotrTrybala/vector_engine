package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.HandshakeCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.HandshakeCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandshakeCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final HandshakeCommandParser parser = new HandshakeCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {"HANDSHAKE", "handshake", "  HandShake;  "})
    void acceptsHandshake(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "HANDSHAKE now", "HAND SHAKE", "QUERY", "`HANDSHAKE`"})
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesHandshakeCommand() throws CommandException {
        Command command = parser.parse(tokens("HANDSHAKE"));

        assertInstanceOf(HandshakeCommand.class, command);
    }
}
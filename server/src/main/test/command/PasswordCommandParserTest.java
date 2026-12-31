package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.PasswordCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.PasswordCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PasswordCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final PasswordCommandParser parser = new PasswordCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "PASSWORD secret",
            "password secret",
            "  PASSWORD   secret;  ",
            "PASSWORD `p@ss word; = ()`"
    })
    void acceptsPasswordCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "PASSWORD",
            "PASSWORD two words",
            "PASSWORD pa=ss",
            "USE secret",
            "`PASSWORD` secret"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesPasswordCommand() throws CommandException {
        PasswordCommand command = (PasswordCommand) parser.parse(tokens("PASSWORD secret"));

        assertInstanceOf(PasswordCommand.class, command);
        assertEquals("secret", command.getPassword());
    }
}
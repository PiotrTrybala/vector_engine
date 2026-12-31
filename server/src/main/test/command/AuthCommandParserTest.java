package pl.piotrtrybala.database.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.handlers.AuthCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.AuthCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final AuthCommandParser parser = new AuthCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "AUTH user secret",
            "auth user secret",
            "  AUTH   user   secret;  ",
            "AUTH user `pass word`"
    })
    void acceptsAuthCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "AUTH",
            "AUTH user",
            "AUTH user secret extra",
            "USE user secret",
            "`AUTH` user secret"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesAuthCommand() throws CommandException {
        Command command = parser.parse(tokens("AUTH user secret"));

        assertInstanceOf(AuthCommand.class, command);
    }
}
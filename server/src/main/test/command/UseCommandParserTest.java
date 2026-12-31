package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.UseCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.UseCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UseCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final UseCommandParser parser = new UseCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "USE docs",
            "use docs",
            "  USE   docs;  ",
            "USE `my docs`"
    })
    void acceptsUseCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "USE",
            "USE my docs",
            "SHOW docs",
            "`USE` docs"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesUseCommand() throws CommandException {
        UseCommand command = (UseCommand) parser.parse(tokens("USE docs"));

        assertInstanceOf(UseCommand.class, command);
        assertEquals("docs", command.getCollectionName());
    }
}
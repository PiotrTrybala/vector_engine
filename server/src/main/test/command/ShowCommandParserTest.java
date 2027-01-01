package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.enums.UseTarget;
import pl.piotrtrybala.database.command.handlers.ShowCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.ShowCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final ShowCommandParser parser = new ShowCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "SHOW COLLECTIONS",
            "show collections",
            "  SHOW   COLLECTIONS;  ",
            "SHOW USER;"
    })
    void acceptsShowCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "SHOW",
            "SHOW ALL COLLECTIONS",
            "USE COLLECTIONS",
            "`SHOW` COLLECTIONS",
            "SHOW `USER`"
    })
    void rejectsOtherInput(String command) throws CommandException {
        System.out.println(command);
        boolean ok = parser.canParse(tokens(command));
        assertFalse(ok);
    }

    @Test
    void parseCreatesShowCommand() throws CommandException {
        ShowCommand command = (ShowCommand) parser.parse(tokens("SHOW COLLECTIONS"));

        assertInstanceOf(ShowCommand.class, command);
        assertEquals(UseTarget.COLLECTIONS, command.getUseTarget());
    }
}
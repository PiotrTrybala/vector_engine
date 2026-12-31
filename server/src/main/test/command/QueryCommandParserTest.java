package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.QueryCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.QueryCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final QueryCommandParser parser = new QueryCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "QUERY abc",
            "query abc",
            "  QUERY   abc;  ",
            "QUERY `find similar, please`"
    })
    void acceptsQueryCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "QUERY",
            "QUERY two words",
            "SELECT abc",
            "`QUERY` abc"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesQueryCommand() throws CommandException {
        QueryCommand command = (QueryCommand) parser.parse(tokens("QUERY abc"));

        assertInstanceOf(QueryCommand.class, command);
        assertEquals("abc", command.getSessionToken());
    }
}
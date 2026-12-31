package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.enums.OperatorType;
import pl.piotrtrybala.database.command.enums.SelectType;
import pl.piotrtrybala.database.command.expression.Expression;
import pl.piotrtrybala.database.command.expression.Node;
import pl.piotrtrybala.database.command.handlers.SelectCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.SelectCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SelectCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final SelectCommandParser parser = new SelectCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "SELECT METADATA FROM docs",
            "select metadata from docs;",
            "SELECT METADATA FROM docs WHERE id = 1"
    })
    void acceptsSelectCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "SELECT",
            "SELECT METADATA",
            "SELECT METADATA docs FROM",
            "UPDATE METADATA FROM docs",
            "SELECT METADATA `FROM` docs"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesSelectCommand() throws CommandException {
        SelectCommand command = (SelectCommand) parser.parse(tokens("SELECT METADATA FROM docs WHERE id = 1"));

        assertInstanceOf(SelectCommand.class, command);
        assertEquals(SelectType.METADATA, command.getType());
        assertEquals("docs", command.getNamespaceName());
        assertEquals(new Expression(new Node(new Node.Value("id", OperatorType.EQUALS, 1))), command.getWhere());
    }
}
package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.handlers.CreateCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.CreateCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CreateCommandParserTest {

    private final Tokenizer tokenizer = new Tokenizer();
    private final CreateCommandParser parser = new CreateCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "CREATE COLLECTION docs",
            "create collection docs",
            "  CREATE   COLLECTION   docs;  ",
            "CREATE COLLECTION `my docs`"
    })
    void acceptsCreateCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "CREATE",
            "CREATE COLLECTION",
            "CREATE COLLECTION docs extra",
            "CREATE TABLE docs",
            "DROP COLLECTION docs",
            "`CREATE` COLLECTION docs"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesCreateCommand() throws CommandException {
        CreateCommand command = (CreateCommand) parser.parse(tokens("CREATE COLLECTION docs"));

        assertInstanceOf(CreateCommand.class, command);
        assertEquals("docs", command.getName());
    }
}
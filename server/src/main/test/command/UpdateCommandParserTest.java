package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.enums.UpdateEntityType;
import pl.piotrtrybala.database.command.handlers.UpdateCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.UpdateCommand;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateCommandParserTest {

    private static final String VALID = "UPDATE docs TYPE EMBEDDING VALUE `hello` WHERE id = 1";

    private final Tokenizer tokenizer = new Tokenizer();
    private final UpdateCommandParser parser = new UpdateCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            VALID,
            "update docs type embedding value `hello` where id = 1"
    })
    void acceptsUpdateCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "UPDATE",
            "UPDATE docs",
            "UPDATE docs TYPE EMBEDDING",
            "UPDATE docs EMBEDDING VALUE `hello`",
            "INSERT docs TYPE EMBEDDING VALUE `hello`"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseReadsCollectionAndType() throws CommandException {
        Command command = parser.parse(tokens(VALID));

        UpdateCommand update = assertInstanceOf(UpdateCommand.class, command);
        assertEquals("docs", update.getCollectionName());
        assertEquals(UpdateEntityType.EMBEDDING, update.getType());
        assertNotNull(update.getWhere());
    }
}
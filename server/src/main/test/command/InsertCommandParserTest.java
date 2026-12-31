package command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.Command;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.enums.EmbeddingType;
import pl.piotrtrybala.database.command.handlers.InsertCommandParser;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;
import pl.piotrtrybala.database.command.types.InsertCommand;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InsertCommandParserTest {

    private static final String VALID = "INSERT INTO docs TYPE TEXT BEGIN `hello world` END";

    private final Tokenizer tokenizer = new Tokenizer();
    private final InsertCommandParser parser = new InsertCommandParser();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            VALID,
            "insert into docs type TEXT begin `hello world` end",
            "INSERT INTO docs TYPE TEXT\nBEGIN\n`hello, world; END`\nEND;",
            "INSERT INTO docs TYPE TEXT BEGIN hello END"
    })
    void acceptsInsertCommands(String command) throws CommandException {
        assertTrue(parser.canParse(tokens(command)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "INSERT",
            "INSERT docs TYPE TEXT BEGIN `a` END",
            "INSERT INTO docs TYPE TEXT `a` END",
            "INSERT INTO docs TYPE TEXT BEGIN `a`",
            "INSERT INTO docs TYPE TEXT BEGIN hello world END",
            "UPDATE INTO docs TYPE TEXT BEGIN `a` END",
            "INSERT INTO docs TYPE TEXT `BEGIN` `a` END"
    })
    void rejectsOtherInput(String command) throws CommandException {
        assertFalse(parser.canParse(tokens(command)));
    }

    @Test
    void parseCreatesInsertCommand() throws CommandException {
        InsertCommand command = (InsertCommand) parser.parse(tokens(VALID));

        assertInstanceOf(InsertCommand.class, command);
        assertEquals("docs", command.getCollectionName());
        assertEquals(EmbeddingType.TEXT, command.getType());
        assertEquals("hello world", new String(command.getData(), StandardCharsets.UTF_8));
    }
}
package command;

import org.junit.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pl.piotrtrybala.database.command.CommandClassifier;
import pl.piotrtrybala.database.command.TokenCommandClassifier;
import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.tokenizer.Token;
import pl.piotrtrybala.database.command.tokenizer.Tokenizer;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CommandClassifierTest {


    private final Tokenizer tokenizer = new Tokenizer();
    private final CommandClassifier classifier = new TokenCommandClassifier();

    private List<Token> tokens(String command) throws CommandException {
        return tokenizer.tokenize(command);
    }

    @Test
    public void recognisesSessionCommands() throws CommandException {
        assertTrue(classifier.isHandshakeCommand(tokens("HANDSHAKE")));
        assertTrue(classifier.isQueryCommand(tokens("QUERY abc")));
        assertTrue(classifier.isAuthCommand(tokens("AUTH user secret")));
        assertTrue(classifier.isShowCommand(tokens("SHOW collections")));
        assertTrue(classifier.isUseCommand(tokens("USE docs")));
        assertTrue(classifier.isPasswordCommand(tokens("PASSWORD secret")));
    }

    @Test
    public void recognisesDataCommands() throws CommandException {
        assertTrue(classifier.isCreateCommand(tokens("CREATE COLLECTION docs")));
        assertTrue(classifier.isInsertCommand(tokens("INSERT INTO docs TYPE text BEGIN `hello world` END")));
        assertTrue(classifier.isUpdateCommand(tokens("UPDATE docs TYPE METADATA VALUE [a] WHERE id = 1")));
        assertTrue(classifier.isSelectCommand(tokens("SELECT METADATA FROM docs")));
    }

    @Test
    public void keywordsAreCaseInsensitive() throws CommandException {
        assertTrue(classifier.isCreateCommand(tokens("create collection docs")));
    }

    @Test
    public void quotedKeywordIsAValue() throws CommandException {
        assertFalse(classifier.isHandshakeCommand(tokens("`HANDSHAKE`")));
    }

    @Test
    public void rejectsWrongLengthOrKeyword() throws CommandException {
        assertFalse(classifier.isHandshakeCommand(tokens("HANDSHAKE now")));
        assertFalse(classifier.isAuthCommand(tokens("AUTH user")));
        assertFalse(classifier.isCreateCommand(tokens("CREATE TABLE docs")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "UPDATE", "UPDATE docs", "SELECT", "SELECT METADATA"})
    void incompleteInputIsRejectedWithoutCrashing(String command) throws CommandException {
        List<Token> tokens = tokens(command);

        assertFalse(classifier.isUpdateCommand(tokens));
        assertFalse(classifier.isSelectCommand(tokens));
    }
}

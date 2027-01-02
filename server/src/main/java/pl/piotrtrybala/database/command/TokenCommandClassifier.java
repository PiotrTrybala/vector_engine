package pl.piotrtrybala.database.command;

import pl.piotrtrybala.database.command.enums.Keyword;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.List;

public class TokenCommandClassifier implements CommandClassifier {
    @Override
    public boolean isHandshakeCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 1 && tokens.getFirst().isKeyword(Keyword.HANDSHAKE);
    }

    @Override
    public boolean isQueryCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 2 && tokens.getFirst().isKeyword(Keyword.QUERY);
    }

    @Override
    public boolean isAuthCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 3 && tokens.getFirst().isKeyword(Keyword.AUTH);
    }

    @Override
    public boolean isCreateCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 3
                && tokens.getFirst().isKeyword(Keyword.CREATE)
                && tokens.get(1).isKeyword(Keyword.COLLECTION);
    }

    @Override
    public boolean isInsertCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 8
                && tokens.getFirst().isKeyword(Keyword.INSERT)
                && tokens.get(1).isKeyword(Keyword.INTO)
                && tokens.get(3).isKeyword(Keyword.TYPE)
                && tokens.get(5).isKeyword(Keyword.BEGIN)
                && tokens.get(7).isKeyword(Keyword.END);
    }

    @Override
    public boolean isUpdateCommand(List<Token> tokens) throws CommandException {
        return tokens.size() >= 5 && tokens.getFirst().isKeyword(Keyword.UPDATE)
                && tokens.get(2).isKeyword(Keyword.TYPE)
                && tokens.get(4).isKeyword(Keyword.VALUE);
    }

    @Override
    public boolean isSelectCommand(List<Token> tokens) throws CommandException {
        return tokens.size() >= 3 && tokens.getFirst().isKeyword(Keyword.SELECT)
                && tokens.get(2).isKeyword(Keyword.FROM);
    }

    @Override
    public boolean isShowCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 2
                && tokens.getFirst().isKeyword(Keyword.SHOW);
    }

    @Override
    public boolean isUseCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 2
                && tokens.getFirst().isKeyword(Keyword.USE);
    }

    @Override
    public boolean isPasswordCommand(List<Token> tokens) throws CommandException {
        return tokens.size() == 2
                && tokens.getFirst().isKeyword(Keyword.PASSWORD);
    }

    @Override
    public boolean isDeleteCommand(List<Token> tokens) throws CommandException {
        return tokens.size() >= 6
                && tokens.getFirst().isKeyword(Keyword.DELETE)
                && tokens.get(2).isKeyword(Keyword.FROM)
                && tokens.get(4).isKeyword(Keyword.WHERE);
    }
}

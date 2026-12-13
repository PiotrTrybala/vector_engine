package pl.piotrtrybala.database.command.tokenizer;

import pl.piotrtrybala.database.command.enums.Keyword;

public class Token {

    private final String token;
    private final TokenType type;
    private final Keyword keyword;

    public enum TokenType {
        VALUE,
        KEYWORD,
        SYMBOL
    }

    public Token(String token, TokenType type, Keyword keyword) {
        this.token = token;
        this.type = type;
        this.keyword = keyword;
    }

    public String getToken() {
        return token;
    }

    public TokenType getType() {
        return type;
    }

    public Keyword getKeyword() {
        return keyword;
    }

    public boolean isKeyword() {
        return type == TokenType.KEYWORD;
    }

    public boolean isKeyword(Keyword expected) {
        return type == TokenType.KEYWORD && keyword == expected;
    }

    public boolean isValue() {
        return type == TokenType.VALUE;
    }

}

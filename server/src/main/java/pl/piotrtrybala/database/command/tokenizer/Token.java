package pl.piotrtrybala.database.command.tokenizer;

import pl.piotrtrybala.database.command.enums.Keyword;

public class Token {

    private String token;
    private TokenType type;
    private Keyword keyword;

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

    public void setToken(String token) {
        this.token = token;
    }

    public TokenType getType() {
        return type;
    }

    public void setType(TokenType type) {
        this.type = type;
    }

    public Keyword getKeyword() {
        return keyword;
    }

    public void setKeyword(Keyword keyword) {
        this.keyword = keyword;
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

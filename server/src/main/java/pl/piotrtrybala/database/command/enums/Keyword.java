package pl.piotrtrybala.database.command.enums;

import pl.piotrtrybala.database.command.CommandException;

import java.util.Locale;

public enum Keyword {
    HANDSHAKE("HANDSHAKE"),
    AUTH("AUTH"),
    CREATE("CREATE"),
    COLLECTION("COLLECTION"),
    USE("USE"),
    INSERT("INSERT"),
    INTO("INTO"),
    TYPE("TYPE"),
    VALUE("VALUE"),
    BEGIN("BEGIN"),
    END("END"),
    UPDATE("UPDATE"),
    EMBEDDING("EMBEDDING"),
    SELECT("SELECT"),
    QUERY("QUERY"),
    WHERE("WHERE"),
    AS("AS"),
    OR("OR"),
    AND("AND"),
    METADATA("METADATA"),
    LIMIT("LIMIT"),
    ORDER("ORDER"),
    BY("BY"),
    SIMILAR("SIMILAR"),
    FROM("FROM"),
    SHOW("SHOW"),
    PASSWORD("PASSWORD"),
    OFFSET("OFFSET"),
    DELETE("DELETE"),;

    private final String keyword;

    Keyword(String keyword) {
        this.keyword = keyword;
    }
    public String getKeyword() {
        return keyword;
    }

    public static boolean is(String source, Keyword keyword) {
        return source != null && source.equals(keyword.toString());
    }

    public static boolean match(String source, Keyword expected) throws CommandException {
        if (source == null || source.isBlank()) {
            throw new CommandException("invalid keyword: expected " + expected);
        }
        try {
            Keyword actual = Keyword.valueOf(source.trim().toUpperCase(Locale.ROOT));
            return actual == expected;
        } catch (IllegalArgumentException e) {
            throw new CommandException("invalid keyword '" + source + "', expected " + expected);
        }
    }
}

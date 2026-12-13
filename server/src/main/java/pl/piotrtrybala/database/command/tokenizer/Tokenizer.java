package pl.piotrtrybala.database.command.tokenizer;

import pl.piotrtrybala.database.command.CommandException;
import pl.piotrtrybala.database.command.enums.Keyword;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Tokenizer {

    private static final String TOKEN_REGEX = "`[^`]*`|\\[[^\\]]*\\]|=|\\(|\\)|[^\\s,;=()]+";
    private static final Pattern TOKEN_PATTERN = Pattern.compile(TOKEN_REGEX);

    public List<Token> tokenize(String command) throws CommandException {
        List<Token> tokens = new ArrayList<>();

        if (command == null || command.trim().isEmpty()) return tokens;

        Matcher matcher = TOKEN_PATTERN.matcher(command);
        while(matcher.find()) {
            String rawToken = matcher.group();
            tokens.add(classifyToken(rawToken));
        }

        return tokens;
    }

    private Token classifyToken(String raw) throws CommandException {
        if ((raw.startsWith("`") && raw.endsWith("`") && raw.length() >= 2)
                || (raw.startsWith("[") && raw.endsWith("]") && raw.length() >= 2)) {
            String unquoted = raw.substring(1, raw.length() - 1);
            return new Token(unquoted, Token.TokenType.VALUE, null);
        }

        if ("=".equals(raw) || "(".equals(raw) || ")".equals(raw)) {
            return new Token(raw, Token.TokenType.SYMBOL, null);
        }

        Optional<Keyword> matchedKeyword = findKeyword(raw);
        return matchedKeyword.map(keyword -> new Token(raw, Token.TokenType.KEYWORD, keyword)).orElseThrow(() -> new CommandException("unknown keyword: " + raw));
    }

    public static Optional<Keyword> findKeyword(String source) {
        if (source == null || source.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Keyword.valueOf(source.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

}

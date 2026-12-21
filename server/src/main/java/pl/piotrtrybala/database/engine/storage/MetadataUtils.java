package pl.piotrtrybala.database.engine.storage;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import pl.piotrtrybala.database.engine.embedder.EmbeddingUtils;

import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MetadataUtils {

    private static final Gson GSON = new Gson();

    public static String hashPassword(String password) {
        return EmbeddingUtils.sha256hash(EmbeddingUtils.toBytes(password.toCharArray()));
    }

    public static HashMap<String, Object> parse(byte[] metadata) {
        if (metadata == null || metadata.length == 0) {
            return new HashMap<>();
        }

        String jsonString = new String(metadata, StandardCharsets.UTF_8);
        Type type = new TypeToken<HashMap<String, Object>>() {}.getType();
        Map<String, Object> parsedMap = GSON.fromJson(jsonString, type);

        return parsedMap instanceof HashMap ? (HashMap<String, Object>) parsedMap : new HashMap<>(parsedMap);
    }

    public static byte[] save(HashMap<String, Object> metadata) {
        if (metadata == null) {
            return new byte[0];
        }
        String jsonString = GSON.toJson(metadata);
        return jsonString.getBytes(StandardCharsets.UTF_8);
    }

    public static List<String> splitSqlStatements(String sql) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        int blockDepth = 0; // Tracks BEGIN ... END depth inside triggers/blocks
        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;
        boolean inLineComment = false;

        int len = sql.length();
        for (int i = 0; i < len; i++) {
            char c = sql.charAt(i);
            char next = (i + 1 < len) ? sql.charAt(i + 1) : '\0';

            if (inLineComment) {
                current.append(c);
                if (c == '\n') {
                    inLineComment = false;
                }
                continue;
            }

            if (!inSingleQuote && !inDoubleQuote && c == '-' && next == '-') {
                inLineComment = true;
                current.append(c).append(next);
                i++;
                continue;
            }

            if (!inDoubleQuote && c == '\'') {
                if (inSingleQuote && next == '\'') {
                    // Escaped single quote ('') inside string literal
                    current.append(c).append(next);
                    i++;
                    continue;
                }
                inSingleQuote = !inSingleQuote;
                current.append(c);
                continue;
            }

            if (!inSingleQuote && c == '"') {
                if (inDoubleQuote && next == '"') {
                    // Escaped double quote ("") inside identifier
                    current.append(c).append(next);
                    i++;
                    continue;
                }
                inDoubleQuote = !inDoubleQuote;
                current.append(c);
                continue;
            }

            if (!inSingleQuote && !inDoubleQuote) {
                if (isWordAt(sql, i, "BEGIN") && isTriggerOrBlockBegin(sql, i)) {
                    blockDepth++;
                    current.append(sql, i, i + 5);
                    i += 4; // Loop increments i by 1 -> advance by 5 total
                    continue;
                }

                if (blockDepth > 0 && isWordAt(sql, i, "END")) {
                    blockDepth--;
                    current.append(sql, i, i + 3);
                    i += 2; // Loop increments i by 1 -> advance by 3 total
                    continue;
                }

                if (c == ';' && blockDepth == 0) {
                    String stmt = stripCommentLines(current.toString()).trim();
                    if (!stmt.isEmpty()) {
                        statements.add(stmt);
                    }
                    current.setLength(0);
                    continue;
                }
            }

            current.append(c);
        }

        String tail = stripCommentLines(current.toString()).trim();
        if (!tail.isEmpty()) {
            statements.add(tail);
        }

        return statements;
    }

    private static String stripCommentLines(String chunk) {
        StringBuilder sb = new StringBuilder();
        for (String line : chunk.split("\\R")) {
            String trimmed = line.trim();
            if (!trimmed.startsWith("--")) {
                sb.append(line).append('\n');
            }
        }
        return sb.toString();
    }

    private static boolean isWordAt(String sql, int index, String word) {
        int wordLen = word.length();
        if (index + wordLen > sql.length()) {
            return false;
        }
        if (!sql.regionMatches(true, index, word, 0, wordLen)) {
            return false;
        }
        boolean leftOk = index == 0 || isIdentifierPart(sql.charAt(index - 1));
        int afterIdx = index + wordLen;
        boolean rightOk = afterIdx == sql.length() || isIdentifierPart(sql.charAt(afterIdx));
        return leftOk && rightOk;
    }

    private static boolean isTriggerOrBlockBegin(String sql, int beginIndex) {
        int after = beginIndex + 5;
        while (after < sql.length() && Character.isWhitespace(sql.charAt(after))) {
            after++;
        }
        return !isWordAt(sql, after, "TRANSACTION")
                && !isWordAt(sql, after, "DEFERRED")
                && !isWordAt(sql, after, "IMMEDIATE")
                && !isWordAt(sql, after, "EXCLUSIVE");
    }

    private static boolean isIdentifierPart(char c) {
        return !Character.isLetterOrDigit(c) && c != '_';
    }

}

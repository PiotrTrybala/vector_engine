package pl.piotrtrybala.database.command.expression;

import pl.piotrtrybala.database.command.enums.ConditionType;
import pl.piotrtrybala.database.command.tokenizer.Token;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ExpressionUtils {

    public static Object parseValue(String raw) {
        if (raw == null) return null;

        String trimmed = raw.trim();

        // string
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) || (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
            return raw.substring(1, raw.length() - 1);
        }

        // boolean
        if ("true".equalsIgnoreCase(trimmed)) {
            return Boolean.TRUE;
        }

        if ("false".equalsIgnoreCase(trimmed)) {
            return Boolean.FALSE;
        }

        // integer
        try {
            return Integer.parseInt(trimmed);
        } catch(NumberFormatException ignored) {}

        // double
        try {
            return Double.parseDouble(trimmed);
        } catch(NumberFormatException ignored) {}

        // array of floats
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            String inner = trimmed.substring(1, trimmed.length() - 1).trim();
            if (inner.isEmpty()) {
                return new float[0];
            }
            try {
                String[] parts = inner.split(",");
                float[] result = new float[parts.length];
                for (int i = 0; i < parts.length; i++) {
                    result[i] = Float.parseFloat(parts[i].trim());
                }
                return result;
            } catch (NumberFormatException ignored) {
                return null;
            }
        }

        return tryParseFloatArray(trimmed);
    }

    private static float[] tryParseFloatArray(String trimmed) {
        String candidate = trimmed;
        if (candidate.startsWith("[") && candidate.endsWith("]")) {
            candidate = candidate.substring(1, candidate.length() - 1).trim();
            if (candidate.isEmpty()) {
                return new float[0];
            }
        }

        if (!candidate.contains(",")) {
            return null;
        }

        String[] parts = candidate.split(",", -1);
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].trim();
            if (part.isEmpty()) {
                return null;
            }
            try {
                float value = Float.parseFloat(part);
                if (!Float.isFinite(value)) {
                    return null;
                }
                result[i] = value;
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return result;
    }

    public static List<List<Token>> splitExpression(List<Token> tokens) {
        List<List<Token>> segments = new ArrayList<>();
        List<Token> tmp = new ArrayList<>();
        for (Token token : tokens) {
            if (ConditionType.is(token.getToken(), ConditionType.OR) || ConditionType.is(token.getToken(), ConditionType.AND)) {
                segments.add(new ArrayList<>(tmp));
                segments.add(new ArrayList<>(Collections.singleton(token)));
                tmp.clear();
            } else {
                tmp.add(token);
            }
        }

        segments.add(tmp);
        return segments;
    }

}

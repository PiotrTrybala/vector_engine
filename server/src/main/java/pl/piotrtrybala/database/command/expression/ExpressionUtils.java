package pl.piotrtrybala.database.command.expression;

import pl.piotrtrybala.database.command.enums.ConditionType;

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

        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) || (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
            return trimmed.substring(1, trimmed.length() - 1);
        }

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

        return null;
    }

    public static List<List<String>> splitExpression(List<String> tokens) {
        List<List<String>> segments = new ArrayList<>();
        List<String> tmp = new ArrayList<>();
        for (String token : tokens) {
            if (ConditionType.is(token, ConditionType.OR) || ConditionType.is(token, ConditionType.AND)) {
                segments.add(new ArrayList<>(tmp));
                segments.add(new ArrayList<>(Collections.singleton(token.toUpperCase())));
                tmp.clear();
            } else {
                tmp.add(token);
            }
        }

        segments.add(tmp);
        return segments;
    }

}

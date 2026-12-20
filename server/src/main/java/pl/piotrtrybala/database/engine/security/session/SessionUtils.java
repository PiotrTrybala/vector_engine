package pl.piotrtrybala.database.engine.security.session;

import java.util.Random;

public class SessionUtils {

    private static final String CHARSET = "qwertyuiopasdfghjklzxcvbnmQWERTYUIOPASDFGHJKLZXCVBNM0123456789";
    private static final int SESSION_TOKEN_LENGTH = 64;
    private static final Random random = new Random();

    public static String generateSessionToken() {
        StringBuilder token = new StringBuilder();
        for (int i = 0; i < SESSION_TOKEN_LENGTH; i++) {
            token.append(CHARSET.charAt(random.nextInt(CHARSET.length())));
        }
        return token.toString();
    }

}

package pl.piotrtrybala.database.executor.async.results;


import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.AsyncResult;

import java.util.HashMap;


public class AuthResult implements AsyncResult {

    private static final Gson GSON = new Gson();

    private final String sessionToken;

    public AuthResult(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    @Override
    public Object getResult() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("sessionToken", sessionToken);
        return GSON.toJson(result).toCharArray();
    }

//    private static final Logger LOGGER = LogManager.getLogger(AuthResult.class.getName());
//
//    private final AuthCommand command;
//
//    public AuthResult(AuthCommand command) {
//        this.command = command;
//    }
//
//    @Override
//    public char[] getResult() {
//
//        try {
//            Optional<User> user = AuthenticationManager.getInstance().authenticateUser(
//                    command.getUsername(),
//                    command.getPassword()
//            );
//            if (user.isEmpty()) {
//                return "User is not found".toCharArray();
//            }
//
//            c
//
//        } catch (Exception e) {
//            LOGGER.error("failed to authenticate user: {}", e.getMessage());
//            return "Failed to authenticate user".toCharArray();
//        }
//        return "OK".toCharArray();
//    }
}

package pl.piotrtrybala.database.executor.async.results;


import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.AsyncResult;

import java.util.HashMap;
import java.util.Map;


public class AuthResult extends BaseResult implements AsyncResult {

    private String sessionToken;

    public AuthResult() {}

    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .data(new HashMap<>(Map.of(
                        "sessionToken", this.sessionToken
                )))
                .build()
                .toCharArray();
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

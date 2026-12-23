package pl.piotrtrybala.database.engine.executor.database.results;


import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;

import java.util.HashMap;
import java.util.Map;


public class AuthResult extends BaseResult implements Result {

    private int userId;
    private String username;
    private String sessionToken;

    public AuthResult() {
        super(Source.HANDSHAKE);
    }

    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .data(new HashMap<>(Map.of(
                        "userId", String.valueOf(this.userId),
                        "username", this.username,
                        "sessionToken", this.sessionToken
                )))
                .build()
                .toCharArray();
    }
}

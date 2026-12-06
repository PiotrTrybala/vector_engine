package pl.piotrtrybala.database.executor.async.results;


import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;

import java.util.HashMap;
import java.util.Map;


public class AuthResult extends BaseResult implements AsyncResult {

    private String sessionToken;

    public AuthResult() {
        super(Source.HANDSHAKE);
    }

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
}

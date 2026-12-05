package pl.piotrtrybala.database.executor.async.results;

import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.AsyncResult;
import pl.piotrtrybala.database.executor.enums.ExecutorError;

import java.util.HashMap;

public class ResultBuilder {

    private Status status;
    private Object data;
    private Error error;

    private ResultBuilder() {
    }

    public ResultBuilder status(Status status) {
        this.status = status;
        return this;
    }

    public ResultBuilder data(AsyncResult data) {
        this.data = data.getResult();
        return this;
    }

    public ResultBuilder error(Error error) {
        this.error = error;
        return this;
    }

    public String build() throws Exception {
        Gson gson = new Gson();
        HashMap<String, Object> result = new HashMap<>();
        if (status == null) {
            throw new Exception("status is null");
        }
        result.put("status", status.getStatus());

        if (error != null) {
            result.put("error", error.getMessage());
        }

        if (data != null) {
            result.put("data", data);
        }

        return gson.toJson(result);
    }
}

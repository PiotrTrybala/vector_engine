package pl.piotrtrybala.database.engine.executor.database.results;

import com.google.gson.Gson;
import pl.piotrtrybala.database.engine.executor.database.results.base.Error;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;

import java.util.HashMap;

public class ResultBuilder {

    private Status status;
    private Error error;
    private HashMap<String, Object> data;

    private ResultBuilder() {
    }

    public static ResultBuilder newBuilder() {
        return new ResultBuilder();
    }

    public ResultBuilder status(Status status) {
        this.status = status;
        return this;
    }

    public ResultBuilder data(HashMap<String, Object> data) {
        this.data = data;
        return this;
    }

    public ResultBuilder error(Error error) {
        this.error = error;
        return this;
    }

    public String build() {
        Gson gson = new Gson();
        HashMap<String, Object> result = new HashMap<>();

        if (status != null) {
            result.put("status", status.getStatus());
        }
        if (error != null) {
            result.put("error", error.getMessage());
        }
        if (data != null) {
            result.put("data", data);
        }

        return gson.toJson(result);
    }
}

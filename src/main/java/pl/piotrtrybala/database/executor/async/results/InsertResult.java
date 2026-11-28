package pl.piotrtrybala.database.executor.async.results;

import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.AsyncResult;

import java.util.HashMap;

public class InsertResult implements AsyncResult {

    private static final Gson GSON = new Gson();

    private final int id;
    private final float[] vector;

    public InsertResult(int id, float[] vector) {
        this.id = id;
        this.vector = vector;
    }

    @Override
    public char[] getResult() {
        HashMap<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("vector", vector);
        return GSON.toJson(response).toCharArray();
    }
}

package pl.piotrtrybala.database.executor.async.results;

import com.google.gson.Gson;
import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;

import java.util.HashMap;
import java.util.Map;

public class InsertResult extends BaseResult implements AsyncResult {


    private final int id;
    private final float[] vector;

    public InsertResult(int id, float[] vector) {
        super(Source.QUERY);
        this.id = id;
        this.vector = vector;
    }

    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .data(new HashMap<>(Map.of(
                        "id", id,
                        "vector", vector
                )))
                .build()
                .toCharArray();
    }
}

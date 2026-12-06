package pl.piotrtrybala.database.executor.async.results;

import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;

import java.util.HashMap;
import java.util.Map;

public class CreateResult extends BaseResult implements AsyncResult {

    private final String name;

    public CreateResult(String name) {
        super(Source.QUERY);
        this.name = name;
    }

    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .data(new HashMap<>(Map.of(
                        "name", this.name
                )))
                .build()
                .toCharArray();
    }
}

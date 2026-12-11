package pl.piotrtrybala.database.executor.async.results;

import pl.piotrtrybala.database.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.executor.async.results.base.Source;

import java.util.HashMap;
import java.util.Map;

public class CreateResult extends BaseResult implements AsyncResult {

    public CreateResult() {
        super(Source.QUERY);
    }

    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .build()
                .toCharArray();
    }
}

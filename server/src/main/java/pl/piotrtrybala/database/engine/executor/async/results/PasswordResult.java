package pl.piotrtrybala.database.engine.executor.async.results;

import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.Source;

public class PasswordResult extends BaseResult implements AsyncResult {

    public PasswordResult() {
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

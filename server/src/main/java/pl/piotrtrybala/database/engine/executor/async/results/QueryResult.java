package pl.piotrtrybala.database.engine.executor.async.results;

import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.Source;
import pl.piotrtrybala.database.engine.executor.async.results.base.Status;

public class QueryResult extends BaseResult implements AsyncResult {

    public QueryResult() {
        super(Source.QUERY);
    }

    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(Status.OK)
                .build()
                .toCharArray();
    }

    @Override
    public boolean isQueryError() {
        return false;
    }

    @Override
    public boolean isHandshakeError() {
        return false;
    }
}

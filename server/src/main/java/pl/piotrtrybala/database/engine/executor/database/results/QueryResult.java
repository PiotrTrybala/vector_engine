package pl.piotrtrybala.database.engine.executor.database.results;

import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;

public class QueryResult extends BaseResult implements Result {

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

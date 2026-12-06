package pl.piotrtrybala.database.executor.async.results;

import pl.piotrtrybala.database.executor.async.AsyncResult;

public class QueryResult implements AsyncResult {
    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(Status.OK)
                .build()
                .toCharArray();
    }
}

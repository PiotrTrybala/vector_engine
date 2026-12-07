package pl.piotrtrybala.database.executor.async.results.base;

import pl.piotrtrybala.database.executor.Result;
import pl.piotrtrybala.database.executor.async.results.ResultBuilder;

public class ErrorResult extends BaseResult implements AsyncResult {

    public ErrorResult(Source source, Status status, Error error) {
        super(source);
        this.status = status;
        this.error = error;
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

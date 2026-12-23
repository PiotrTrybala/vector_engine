package pl.piotrtrybala.database.engine.executor.database.results;

import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;

public class UseResult extends BaseResult implements Result {

    public UseResult() {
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
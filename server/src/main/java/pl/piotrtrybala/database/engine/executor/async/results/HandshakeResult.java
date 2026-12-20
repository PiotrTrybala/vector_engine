package pl.piotrtrybala.database.engine.executor.async.results;

import pl.piotrtrybala.database.engine.executor.async.results.base.AsyncResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.async.results.base.Source;
import pl.piotrtrybala.database.engine.executor.async.results.base.Status;

public class HandshakeResult extends BaseResult implements AsyncResult {

    public HandshakeResult() {
        super(Source.HANDSHAKE);
    }

    @Override
    public char[] getResult() {
        return ResultBuilder.newBuilder()
                .status(Status.OK)
                .build()
                .toCharArray();
    }
}

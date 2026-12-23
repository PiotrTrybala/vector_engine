package pl.piotrtrybala.database.engine.executor.database.results;

import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;

public class HandshakeResult extends BaseResult implements Result {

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

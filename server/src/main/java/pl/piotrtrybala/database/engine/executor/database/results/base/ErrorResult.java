package pl.piotrtrybala.database.engine.executor.database.results.base;

import pl.piotrtrybala.database.engine.executor.database.results.ResultBuilder;

import java.util.HashMap;

public class ErrorResult extends BaseResult implements Result {

    public ErrorResult(Source source, Status status, Error error) {
        super(source);
        this.status = status;
        this.error = error;
    }

    private HashMap<String, Object> data;

    public HashMap<String, Object> getData() {
        return data;
    }

    public void setData(HashMap<String, Object> data) {
        this.data = data;
    }

    @Override
    public char[] getResult() {

        ResultBuilder builder = ResultBuilder.newBuilder()
                .status(status)
                .error(error);

        if (this.data != null) {
            builder = builder.data(this.data);
        }

        return builder.build().toCharArray();
    }
}

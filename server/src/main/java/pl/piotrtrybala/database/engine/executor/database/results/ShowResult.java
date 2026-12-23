package pl.piotrtrybala.database.engine.executor.database.results;

import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.storage.types.Collection;
import pl.piotrtrybala.database.engine.storage.types.Embedding;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShowResult extends BaseResult implements Result {

    private Collection collection = null;
    private User user = null;
    private List<Collection> collections = null;
    private List<Embedding> embeddings = null;

    public ShowResult() {
        super(Source.QUERY);
    }

    public ShowResult(Collection collection, User user, List<Collection> collections, List<Embedding> embeddings) {
        super(Source.QUERY);
        this.collection = collection;
        this.user = user;
        this.collections = collections;
        this.embeddings = embeddings;
    }

    @Override
    public char[] getResult() {
        if (collection != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "name", collection.getName()
                    )))
                    .build()
                    .toCharArray();
        }

        if (user != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "name", user.getUsername()
                    )))
                    .build()
                    .toCharArray();
        }

        if (collections != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "collections", collections.stream().map(Collection::getName).toList()
                    )))
                    .build()
                    .toCharArray();
        }

        if (embeddings != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "count", embeddings.size()
                    )))
                    .build()
                    .toCharArray();
        }

        return ResultBuilder.newBuilder()
                .status(status)
                .error(error)
                .build()
                .toCharArray();
    }
}

package pl.piotrtrybala.database.engine.executor.database.results;

import pl.piotrtrybala.database.engine.executor.database.results.base.Result;
import pl.piotrtrybala.database.engine.executor.database.results.base.BaseResult;
import pl.piotrtrybala.database.engine.executor.database.results.base.Source;
import pl.piotrtrybala.database.engine.executor.database.results.base.Status;
import pl.piotrtrybala.database.engine.storage.types.Namespace;
import pl.piotrtrybala.database.engine.storage.types.Embedding;
import pl.piotrtrybala.database.engine.storage.types.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShowResult extends BaseResult implements Result {

    private Namespace namespace = null;
    private User user = null;
    private List<Namespace> namespaces = null;
    private List<Embedding> embeddings = null;

    public ShowResult() {
        super(Source.QUERY);
    }

    public ShowResult(Namespace namespace, User user, List<Namespace> namespaces, List<Embedding> embeddings) {
        super(Source.QUERY);
        this.namespace = namespace;
        this.user = user;
        this.namespaces = namespaces;
        this.embeddings = embeddings;
    }

    @Override
    public char[] getResult() {
        if (namespace != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "name", namespace.getName()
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

        if (namespaces != null) {
            return ResultBuilder.newBuilder()
                    .status(Status.OK)
                    .data(new HashMap<>(Map.of(
                            "collections", namespaces.stream().map(Namespace::getName).toList()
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

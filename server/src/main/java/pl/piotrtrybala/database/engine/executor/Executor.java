package pl.piotrtrybala.database.engine.executor;

public interface Executor<T, P> {
    T execute(P payload);
}

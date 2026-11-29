package pl.piotrtrybala.database.executor;

public interface Executor<T, P> {
    T execute(P payload);
}

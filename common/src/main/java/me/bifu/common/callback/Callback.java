package me.bifu.common.callback;

public interface Callback<E> {
    void execute(E callback);
    default void error(Throwable exception) {}
}

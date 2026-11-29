package ir.ac.kntu.api;

public interface ItemFilter<T> {
    boolean check(T item);
}
package smartdelivery.ds;

import java.util.EmptyStackException;

/**
 * Custom LIFO Stack implemented with a singly linked list.
 * Used for Dispatch Undo / Rollback operations.
 * Time Complexity: push O(1), pop O(1), peek O(1).
 */
public class CustomStack<T> {

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data, Node<E> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T item) {
        top = new Node<>(item, top);
        size++;
    }

    public T pop() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        T data = top.data;
        top = top.next;
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) return null;
        return top.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }
}

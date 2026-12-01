package smartdelivery.ds;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Custom FIFO Queue implemented using a singly linked node chain.
 * Time Complexity: enqueue O(1), dequeue O(1), peek O(1).
 */
public class CustomQueue<T> implements Iterable<T> {

    private static class Node<E> {
        E data;
        Node<E> next;

        Node(E data) {
            this.data = data;
        }
    }

    private Node<T> front;
    private Node<T> rear;
    private int size;

    public void enqueue(T item) {
        Node<T> node = new Node<>(item);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    public T dequeue() {
        if (isEmpty()) {
            throw new NoSuchElementException("Queue is empty");
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) return null;
        return front.data;
    }

    public boolean removeItem(T item) {
        Node<T> prev = null;
        Node<T> curr = front;
        while (curr != null) {
            if ((item == null && curr.data == null) || (item != null && item.equals(curr.data))) {
                if (prev == null) {
                    front = curr.next;
                } else {
                    prev.next = curr.next;
                }
                if (curr == rear) {
                    rear = prev;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> curr = front;

            @Override
            public boolean hasNext() {
                return curr != null;
            }

            @Override
            public T next() {
                if (curr == null) throw new NoSuchElementException();
                T data = curr.data;
                curr = curr.next;
                return data;
            }
        };
    }
}

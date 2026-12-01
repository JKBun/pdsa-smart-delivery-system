package smartdelivery.ds;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Custom Binary Min-Heap Priority Queue.
 * Used for Smart Express Priority Dispatch and Dijkstra's Shortest Path.
 * Time Complexity: insert O(log n), extractMin O(log n), peek O(1).
 */
public class MinHeapPriorityQueue<T> {

    private final List<T> heap;
    private final Comparator<T> comparator;

    public MinHeapPriorityQueue(Comparator<T> comparator) {
        this.heap = new ArrayList<>();
        this.comparator = comparator;
    }

    public void insert(T item) {
        heap.add(item);
        siftUp(heap.size() - 1);
    }

    public T extractMin() {
        if (heap.isEmpty()) {
            throw new NoSuchElementException("Priority queue is empty");
        }
        T min = heap.get(0);
        T last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    public T peek() {
        return heap.isEmpty() ? null : heap.get(0);
    }

    public boolean remove(T item) {
        int idx = heap.indexOf(item);
        if (idx < 0) return false;
        int lastIdx = heap.size() - 1;
        if (idx == lastIdx) {
            heap.remove(lastIdx);
            return true;
        }
        T last = heap.remove(lastIdx);
        heap.set(idx, last);
        siftDown(idx);
        siftUp(idx);
        return true;
    }

    public void rebuild() {
        for (int i = (heap.size() / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }

    public List<T> toList() {
        return new ArrayList<>(heap);
    }

    private void siftUp(int idx) {
        while (idx > 0) {
            int parent = (idx - 1) / 2;
            if (comparator.compare(heap.get(idx), heap.get(parent)) < 0) {
                swap(idx, parent);
                idx = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int idx) {
        int n = heap.size();
        while (true) {
            int left = 2 * idx + 1;
            int right = 2 * idx + 2;
            int smallest = idx;

            if (left < n && comparator.compare(heap.get(left), heap.get(smallest)) < 0) {
                smallest = left;
            }
            if (right < n && comparator.compare(heap.get(right), heap.get(smallest)) < 0) {
                smallest = right;
            }
            if (smallest != idx) {
                swap(idx, smallest);
                idx = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        T tmp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, tmp);
    }
}

package smartdelivery.ds;

/**
 * Custom Hash Table using separate chaining (linked buckets) for O(1) average lookup.
 * Used for instant Parcel Tracking ID lookup.
 */
public class CustomHashMap<K, V> {

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;

    @SuppressWarnings("unchecked")
    public CustomHashMap(int capacity) {
        this.buckets = (Entry<K, V>[]) new Entry[Math.max(16, capacity)];
    }

    public CustomHashMap() {
        this(32);
    }

    private int indexFor(K key) {
        if (key == null) return 0;
        int h = key.hashCode();
        h ^= (h >>> 16);
        return (h & 0x7fffffff) % buckets.length;
    }

    public void put(K key, V value) {
        int idx = indexFor(key);
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        buckets[idx] = new Entry<>(key, value, buckets[idx]);
        size++;
    }

    public V get(K key) {
        int idx = indexFor(key);
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        return get(key) != null;
    }

    public V remove(K key) {
        int idx = indexFor(key);
        Entry<K, V> prev = null;
        Entry<K, V> curr = buckets[idx];
        while (curr != null) {
            if ((key == null && curr.key == null) || (key != null && key.equals(curr.key))) {
                if (prev == null) buckets[idx] = curr.next;
                else prev.next = curr.next;
                size--;
                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    public int size() {
        return size;
    }
}

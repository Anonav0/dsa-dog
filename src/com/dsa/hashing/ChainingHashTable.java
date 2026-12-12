package com.dsa.hashing;

/**
 * Hash Table using Separate Chaining with custom linked {@link Entry} buckets
 * and automatic rehashing when {@code loadFactor() > 0.75}. Built from scratch without
 * {@code java.util.HashMap} or {@code java.util.LinkedList}.
 */
public class ChainingHashTable {

    private static class Entry {
        final int key;
        String value;
        Entry next;

        Entry(int key, String value, Entry next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry[] buckets;
    private int capacity;
    private int size;

    /**
     * Constructs an empty {@code ChainingHashTable} with the given initial {@code capacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(n) where {@code n = capacity}
     *
     * @param capacity initial bucket array length (must be {@code > 0})
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public ChainingHashTable(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.buckets = new Entry[capacity];
        this.size = 0;
    }

    /**
     * Inserts {@code (key, value)} or updates the existing value if {@code key} is already present.
     * Automatically triggers {@code rehash()} when {@code loadFactor() > 0.75}.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1) amortized
     *
     * @param key   integer key
     * @param value associated string value
     */
    public void put(int key, String value) {
        int index = HashFunctions.divisionHash(key, capacity);
        Entry curr = buckets[index];
        while (curr != null) {
            if (curr.key == key) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        buckets[index] = new Entry(key, value, buckets[index]);
        size++;

        if (loadFactor() > 0.75) {
            rehash();
        }
    }

    /**
     * Returns the value mapped to {@code key}, or {@code null} if not found.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1)
     *
     * @param key integer key
     * @return associated value, or {@code null} if absent
     */
    public String get(int key) {
        int index = HashFunctions.divisionHash(key, capacity);
        Entry curr = buckets[index];
        while (curr != null) {
            if (curr.key == key) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    /**
     * Removes the entry with {@code key} from its bucket chain.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1)
     *
     * @param key integer key to remove
     * @return {@code true} if found and removed, {@code false} otherwise
     */
    public boolean remove(int key) {
        int index = HashFunctions.divisionHash(key, capacity);
        Entry prev = null;
        Entry curr = buckets[index];
        while (curr != null) {
            if (curr.key == key) {
                if (prev == null) {
                    buckets[index] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    /**
     * Returns the current load factor {@code (double) size / capacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return load factor
     */
    public double loadFactor() {
        return (double) size / capacity;
    }

    /**
     * Returns the number of stored key-value entries.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return entry count
     */
    public int size() {
        return size;
    }

    /**
     * Returns the current bucket array capacity.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return bucket count
     */
    public int capacity() {
        return capacity;
    }

    /**
     * Prints every bucket index and its linked chain so collisions are clearly visible.
     *
     * <p>Time Complexity: O(n + capacity), Space Complexity: O(1)
     */
    public void display() {
        System.out.printf("  ChainingHashTable (size=%d, capacity=%d, loadFactor=%.2f)%n",
                size, capacity, loadFactor());
        for (int i = 0; i < capacity; i++) {
            StringBuilder sb = new StringBuilder("  [").append(i).append("] -> ");
            Entry curr = buckets[i];
            while (curr != null) {
                sb.append("(").append(curr.key).append(": \"").append(curr.value).append("\") -> ");
                curr = curr.next;
            }
            sb.append("null");
            System.out.println(sb);
        }
    }

    private void rehash() {
        int newCapacity = capacity * 2 + 1;
        System.out.println("  [Rehash] Load factor exceeded 0.75 -> resizing capacity from "
                + capacity + " to " + newCapacity);
        Entry[] oldBuckets = buckets;
        buckets = new Entry[newCapacity];
        capacity = newCapacity;
        size = 0;

        for (Entry head : oldBuckets) {
            Entry curr = head;
            while (curr != null) {
                int idx = HashFunctions.divisionHash(curr.key, capacity);
                buckets[idx] = new Entry(curr.key, curr.value, buckets[idx]);
                size++;
                curr = curr.next;
            }
        }
    }
}

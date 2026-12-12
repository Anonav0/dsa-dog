package com.dsa.hashing;

/**
 * Open Addressing Hash Table built from scratch supporting Linear Probing,
 * Quadratic Probing, and Double Hashing with tombstone ({@code isDeleted}) handling.
 */
public class OpenAddressingHashTable {

    /**
     * Collision-resolution probing strategy.
     */
    public enum ProbingStrategy {
        LINEAR,
        QUADRATIC,
        DOUBLE_HASHING
    }

    private static class Entry {
        int key;
        String value;
        boolean isDeleted;

        Entry(int key, String value) {
            this.key = key;
            this.value = value;
            this.isDeleted = false;
        }
    }

    private final Entry[] table;
    private final int capacity;
    private final ProbingStrategy strategy;
    private final int primeStep;
    private int size;

    /**
     * Constructs an {@code OpenAddressingHashTable} with the specified capacity and probing strategy.
     * Automatically computes {@code primeStep} (largest prime {@code < capacity}) for Double Hashing.
     *
     * <p>Time Complexity: O(capacity), Space Complexity: O(capacity)
     *
     * @param capacity table size (must be {@code >= 3})
     * @param strategy probing strategy
     * @throws IllegalArgumentException if {@code capacity < 3} or {@code strategy == null}
     */
    public OpenAddressingHashTable(int capacity, ProbingStrategy strategy) {
        if (capacity < 3) {
            throw new IllegalArgumentException("Capacity must be at least 3: " + capacity);
        }
        if (strategy == null) {
            throw new IllegalArgumentException("ProbingStrategy cannot be null.");
        }
        this.capacity = capacity;
        this.strategy = strategy;
        this.table = new Entry[capacity];
        this.primeStep = largestPrimeBelow(capacity);
        this.size = 0;
    }

    /**
     * Computes the table index for {@code key} on probe {@code attempt} ({@code 0 <= attempt < capacity}).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param key     integer key
     * @param attempt zero-based probe attempt number
     * @return slot index in {@code [0, capacity - 1]}
     */
    public int probeIndex(int key, int attempt) {
        int h1 = HashFunctions.divisionHash(key, capacity);
        return switch (strategy) {
            case LINEAR -> Math.floorMod(h1 + attempt, capacity);
            case QUADRATIC -> (int) Math.floorMod((long) h1 + (long) attempt * attempt, (long) capacity);
            case DOUBLE_HASHING -> {
                int h2 = HashFunctions.secondaryHash(key, primeStep);
                yield (int) Math.floorMod((long) h1 + (long) attempt * h2, (long) capacity);
            }
        };
    }

    /**
     * Inserts {@code (key, value)} or updates an existing {@code key}. Tracks the first
     * {@code DELETED} tombstone slot while still scanning for an existing matching key.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1)
     *
     * @param key   integer key
     * @param value associated string value
     * @throws IllegalStateException if the table is full or the probe cycle is exhausted
     */
    public void put(int key, String value) {
        int firstDeletedIdx = -1;

        for (int attempt = 0; attempt < capacity; attempt++) {
            int idx = probeIndex(key, attempt);
            Entry slot = table[idx];

            if (slot == null) {
                int target = (firstDeletedIdx != -1) ? firstDeletedIdx : idx;
                table[target] = new Entry(key, value);
                size++;
                return;
            }

            if (slot.isDeleted) {
                if (firstDeletedIdx == -1) {
                    firstDeletedIdx = idx;
                }
            } else if (slot.key == key) {
                slot.value = value;
                return;
            }
        }

        if (firstDeletedIdx != -1) {
            table[firstDeletedIdx] = new Entry(key, value);
            size++;
            return;
        }
        throw new IllegalStateException("Hash table is full or probe cycle exhausted");
    }

    /**
     * Retrieves the value associated with {@code key}, probing past {@code DELETED} tombstones
     * until hitting a truly {@code null} slot.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1)
     *
     * @param key integer key
     * @return associated value, or {@code null} if not found
     */
    public String get(int key) {
        for (int attempt = 0; attempt < capacity; attempt++) {
            int idx = probeIndex(key, attempt);
            Entry slot = table[idx];
            if (slot == null) {
                return null;
            }
            if (!slot.isDeleted && slot.key == key) {
                return slot.value;
            }
        }
        return null;
    }

    /**
     * Marks the matching entry as {@code isDeleted = true} (tombstone) and decrements {@code size}.
     *
     * <p>Time Complexity: O(1) average, O(n) worst; Space Complexity: O(1)
     *
     * @param key integer key to remove
     * @return {@code true} if removed, {@code false} if not found
     */
    public boolean remove(int key) {
        for (int attempt = 0; attempt < capacity; attempt++) {
            int idx = probeIndex(key, attempt);
            Entry slot = table[idx];
            if (slot == null) {
                return false;
            }
            if (!slot.isDeleted && slot.key == key) {
                slot.isDeleted = true;
                slot.value = null;
                size--;
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the number of active (non-deleted) entries.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return active entry count
     */
    public int size() {
        return size;
    }

    /**
     * Prints each slot as {@code (key: value)}, {@code <DELETED>}, or {@code <EMPTY>}.
     *
     * <p>Time Complexity: O(capacity), Space Complexity: O(1)
     */
    public void display() {
        System.out.println("  OpenAddressingHashTable (" + strategy + ", size=" + size + ", capacity=" + capacity
                + (strategy == ProbingStrategy.DOUBLE_HASHING ? ", primeStep=" + primeStep : "") + ")");
        for (int i = 0; i < capacity; i++) {
            Entry slot = table[i];
            if (slot == null) {
                System.out.println("  [" + i + "] <EMPTY>");
            } else if (slot.isDeleted) {
                System.out.println("  [" + i + "] <DELETED>");
            } else {
                System.out.println("  [" + i + "] (" + slot.key + ": \"" + slot.value + "\")");
            }
        }
    }

    private static int largestPrimeBelow(int n) {
        for (int candidate = n - 1; candidate >= 2; candidate--) {
            if (isPrime(candidate)) {
                return candidate;
            }
        }
        return 2;
    }

    private static boolean isPrime(int x) {
        if (x < 2) {
            return false;
        }
        for (int d = 2; d * d <= x; d++) {
            if (x % d == 0) {
                return false;
            }
        }
        return true;
    }
}

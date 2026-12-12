package com.dsa.hashing;

/**
 * Pure-Java implementations of classic Hash Functions built from scratch:
 * Division Method, Multiplication Method (Knuth), Universal Hashing, and
 * Double-Hashing secondary step function.
 */
public final class HashFunctions {

    private static final double KNUTH_A = (Math.sqrt(5.0) - 1.0) / 2.0;

    private HashFunctions() {
    }

    /**
     * Computes a bucket index in {@code [0, tableSize - 1]} using the Division Method.
     * Uses {@link Math#floorMod(int, int)} so negative keys map cleanly without negative indices.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param key       integer key (positive, zero, or negative)
     * @param tableSize number of buckets (must be {@code > 0})
     * @return bucket index in {@code [0, tableSize - 1]}
     * @throws IllegalArgumentException if {@code tableSize <= 0}
     */
    public static int divisionHash(int key, int tableSize) {
        if (tableSize <= 0) {
            throw new IllegalArgumentException("Table size must be positive: " + tableSize);
        }
        return Math.floorMod(key, tableSize);
    }

    /**
     * Computes a bucket index in {@code [0, tableSize - 1]} using Knuth's Multiplication Method
     * with {@code A = (sqrt(5) - 1) / 2}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param key       integer key
     * @param tableSize number of buckets (must be {@code > 0})
     * @return bucket index in {@code [0, tableSize - 1]}
     * @throws IllegalArgumentException if {@code tableSize <= 0}
     */
    public static int multiplicationHash(int key, int tableSize) {
        if (tableSize <= 0) {
            throw new IllegalArgumentException("Table size must be positive: " + tableSize);
        }
        double frac = Math.abs((long) key * KNUTH_A) % 1.0;
        return Math.min(tableSize - 1, (int) Math.floor(tableSize * frac));
    }

    /**
     * Computes a bucket index using Carter-Wegman Universal Hashing:
     * {@code ((a * key + b) mod prime) mod tableSize}, using {@code long} to prevent overflow.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param key       integer key
     * @param tableSize number of buckets (must be {@code > 0})
     * @param a         multiplier in {@code [1, prime - 1]}
     * @param b         offset in {@code [0, prime - 1]}
     * @param prime     prime modulus strictly greater than {@code tableSize}
     * @return bucket index in {@code [0, tableSize - 1]}
     * @throws IllegalArgumentException if parameters violate constraints
     */
    public static int universalHash(int key, int tableSize, int a, int b, int prime) {
        if (tableSize <= 0) {
            throw new IllegalArgumentException("Table size must be positive: " + tableSize);
        }
        if (prime <= tableSize) {
            throw new IllegalArgumentException("Prime (" + prime + ") must be greater than tableSize (" + tableSize + ").");
        }
        if (a < 1 || a >= prime) {
            throw new IllegalArgumentException("Multiplier 'a' must be in [1, " + (prime - 1) + "]: " + a);
        }
        if (b < 0 || b >= prime) {
            throw new IllegalArgumentException("Offset 'b' must be in [0, " + (prime - 1) + "]: " + b);
        }
        long modPrime = Math.floorMod((long) a * key + b, (long) prime);
        return (int) Math.floorMod(modPrime, (long) tableSize);
    }

    /**
     * Secondary hash step function for Double Hashing: {@code primeStep - (key mod primeStep)}.
     * Guaranteed to return a non-zero step in {@code [1, primeStep]}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param key       integer key
     * @param primeStep prime smaller than table capacity (must be {@code > 0})
     * @return non-zero probe step size in {@code [1, primeStep]}
     * @throws IllegalArgumentException if {@code primeStep <= 0}
     */
    public static int secondaryHash(int key, int primeStep) {
        if (primeStep <= 0) {
            throw new IllegalArgumentException("Prime step must be positive: " + primeStep);
        }
        return primeStep - Math.floorMod(key, primeStep);
    }
}

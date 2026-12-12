package com.dsa.disjointset;

/**
 * Pure-Java Disjoint Set (Union-Find) implementation built from scratch,
 * supporting Basic Find/Union, Path Compression, Union by Rank, and Union by Size.
 */
public class DisjointSet {

    private final int[] parent;
    private final int[] rank;
    private final int[] size;
    private final int n;
    private int componentCount;

    /**
     * Constructs a Disjoint Set with {@code n} singleton sets {@code 0..n-1}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param n number of elements (must be {@code > 0})
     * @throws IllegalArgumentException if {@code n <= 0}
     */
    public DisjointSet(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Number of elements must be positive: " + n);
        }
        this.n = n;
        this.parent = new int[n];
        this.rank = new int[n];
        this.size = new int[n];
        this.componentCount = n;

        for (int i = 0; i < n; i++) {
            parent[i] = i;
            rank[i] = 0;
            size[i] = 1;
        }
    }

    /**
     * Finds the root representative of {@code x} without path compression.
     * Useful for observing unflattened tree heights before compression.
     *
     * <p>Time Complexity: O(n) worst-case, Space Complexity: O(1)
     *
     * @param x element index ({@code 0 <= x < n})
     * @return root representative of {@code x}
     * @throws IndexOutOfBoundsException if {@code x} is out of bounds
     */
    public int findBasic(int x) {
        validate(x);
        int curr = x;
        while (parent[curr] != curr) {
            curr = parent[curr];
        }
        return curr;
    }

    /**
     * Finds the root representative of {@code x} using two-pass iterative Path Compression,
     * flattening every visited node directly to the root.
     *
     * <p>Time Complexity: O(alpha(n)) amortized, Space Complexity: O(1)
     *
     * @param x element index ({@code 0 <= x < n})
     * @return root representative of {@code x}
     * @throws IndexOutOfBoundsException if {@code x} is out of bounds
     */
    public int findWithPathCompression(int x) {
        validate(x);
        int root = x;
        while (parent[root] != root) {
            root = parent[root];
        }
        int curr = x;
        while (parent[curr] != root) {
            int next = parent[curr];
            parent[curr] = root;
            curr = next;
        }
        return root;
    }

    /**
     * Naively unites the sets containing {@code x} and {@code y} using {@link #findBasic(int)},
     * attaching {@code rootX} under {@code rootY} without rank or size balancing.
     *
     * <p>Time Complexity: O(n) worst-case, Space Complexity: O(1)
     *
     * @param x first element
     * @param y second element
     * @return {@code true} if two distinct sets were merged, {@code false} if already connected
     * @throws IndexOutOfBoundsException if {@code x} or {@code y} is out of bounds
     */
    public boolean unionBasic(int x, int y) {
        int rootX = findBasic(x);
        int rootY = findBasic(y);
        if (rootX == rootY) {
            return false;
        }
        parent[rootX] = rootY;
        size[rootY] += size[rootX];
        componentCount--;
        return true;
    }

    /**
     * Unites the sets containing {@code x} and {@code y} using Path Compression and
     * Union by Rank (attaching the shallower tree under the deeper tree).
     *
     * <p>Time Complexity: O(alpha(n)) amortized, Space Complexity: O(1)
     *
     * @param x first element
     * @param y second element
     * @return {@code true} if two distinct sets were merged, {@code false} if already connected
     * @throws IndexOutOfBoundsException if {@code x} or {@code y} is out of bounds
     */
    public boolean unionByRank(int x, int y) {
        int rootX = findWithPathCompression(x);
        int rootY = findWithPathCompression(y);
        if (rootX == rootY) {
            return false;
        }
        if (rank[rootX] < rank[rootY]) {
            parent[rootX] = rootY;
            size[rootY] += size[rootX];
        } else if (rank[rootX] > rank[rootY]) {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        } else {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
            rank[rootX]++;
        }
        componentCount--;
        return true;
    }

    /**
     * Unites the sets containing {@code x} and {@code y} using Path Compression and
     * Union by Size (attaching the smaller component under the larger component).
     *
     * <p>Time Complexity: O(alpha(n)) amortized, Space Complexity: O(1)
     *
     * @param x first element
     * @param y second element
     * @return {@code true} if two distinct sets were merged, {@code false} if already connected
     * @throws IndexOutOfBoundsException if {@code x} or {@code y} is out of bounds
     */
    public boolean unionBySize(int x, int y) {
        int rootX = findWithPathCompression(x);
        int rootY = findWithPathCompression(y);
        if (rootX == rootY) {
            return false;
        }
        if (size[rootX] < size[rootY]) {
            parent[rootX] = rootY;
            size[rootY] += size[rootX];
        } else {
            parent[rootY] = rootX;
            size[rootX] += size[rootY];
        }
        componentCount--;
        return true;
    }

    /**
     * Checks whether {@code x} and {@code y} belong to the same disjoint set.
     *
     * <p>Time Complexity: O(alpha(n)) amortized, Space Complexity: O(1)
     *
     * @param x first element
     * @param y second element
     * @return {@code true} if connected
     * @throws IndexOutOfBoundsException if {@code x} or {@code y} is out of bounds
     */
    public boolean isConnected(int x, int y) {
        return findWithPathCompression(x) == findWithPathCompression(y);
    }

    /**
     * Returns the current number of disjoint components.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return component count
     */
    public int getComponentCount() {
        return componentCount;
    }

    /**
     * Returns the size of the component containing {@code x}.
     *
     * <p>Time Complexity: O(alpha(n)) amortized, Space Complexity: O(1)
     *
     * @param x element index
     * @return component size
     * @throws IndexOutOfBoundsException if {@code x} is out of bounds
     */
    public int getComponentSize(int x) {
        return size[findWithPathCompression(x)];
    }

    /**
     * Prints each element {@code 0..n-1} with its {@code Parent}, {@code Root}
     * (computed via {@link #findBasic(int)} so {@code display()} never mutates {@code parent[]}),
     * {@code Rank}, and {@code Size}, plus the total component count.
     *
     * <p>Time Complexity: O(n^2) worst-case (non-mutating), Space Complexity: O(1)
     */
    public void display() {
        System.out.println("  Element | Parent | Root | Rank | Size");
        System.out.println("  --------+--------+------+------+-----");
        for (int i = 0; i < n; i++) {
            System.out.printf("  %7d | %6d | %4d | %4d | %4d%n",
                    i, parent[i], findBasic(i), rank[i], size[i]);
        }
        System.out.println("  Total Disjoint Components: " + componentCount);
    }

    private void validate(int x) {
        if (x < 0 || x >= n) {
            throw new IndexOutOfBoundsException(
                    "Element " + x + " out of bounds for range [0, " + (n - 1) + "].");
        }
    }
}

package com.dsa.dp;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Pure-Java implementations of all 10 Topic 17 Dynamic Programming Algorithms
 * built from scratch. Never mutates caller input arrays or grids.
 */
public final class DynamicProgrammingAlgorithms {

    private DynamicProgrammingAlgorithms() {
    }

    /**
     * Result container for Longest Common Subsequence.
     */
    public record LcsResult(int length, String subsequence) {
    }

    /**
     * Result container for 0/1 Knapsack.
     */
    public record KnapsackResult(int maxValue, List<Integer> selectedIndices) {
    }

    /**
     * Result container for Matrix Chain Multiplication.
     */
    public record McmResult(int minMultiplications, String optimalParenthesization) {
    }

    /**
     * Result container for Coin Change (minimum coins and total unique combinations).
     */
    public record CoinChangeResult(int minCoins, long totalWays) {
    }

    /**
     * Result container for Set Partitioning (Stirling S(n, k) and Bell number B(n)).
     */
    public record PartitionResult(long stirlingS_n_k, long bellNumber) {
    }

    /**
     * Computes the {@code n}-th Fibonacci number ({@code F(0) = 0, F(1) = 1}) using
     * space-optimized bottom-up DP.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param n index in {@code [0, 92]}
     * @return {@code F(n)}
     * @throws IllegalArgumentException if {@code n < 0 || n > 92} (signed 64-bit overflow)
     */
    public static long fibonacci(int n) {
        if (n < 0 || n > 92) {
            throw new IllegalArgumentException("n must be in [0, 92] to fit in signed 64-bit long: " + n);
        }
        if (n <= 1) {
            return n;
        }
        long prev2 = 0L;
        long prev1 = 1L;
        for (int i = 2; i <= n; i++) {
            long curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }

    /**
     * Computes the Longest Common Subsequence of {@code s1} and {@code s2} and
     * reconstructs the subsequence via DP table backtracking.
     *
     * <p>Time Complexity: O(m * n), Space Complexity: O(m * n)
     *
     * @param s1 first string
     * @param s2 second string
     * @return {@link LcsResult} containing length and subsequence
     */
    public static LcsResult longestCommonSubsequence(String s1, String s2) {
        if (s1 == null || s2 == null || s1.isEmpty() || s2.isEmpty()) {
            return new LcsResult(0, "");
        }
        int m = s1.length();
        int n = s2.length();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        StringBuilder lcs = new StringBuilder();
        int i = m;
        int j = n;
        while (i > 0 && j > 0) {
            if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                lcs.append(s1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] >= dp[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return new LcsResult(dp[m][n], lcs.reverse().toString());
    }

    /**
     * Solves the 0/1 Knapsack problem and recovers the 0-based indices of selected items.
     *
     * <p>Time Complexity: O(n * W), Space Complexity: O(n * W)
     *
     * @param weights  item weights
     * @param values   item values
     * @param capacity knapsack capacity
     * @return {@link KnapsackResult} with max value and selected indices
     */
    public static KnapsackResult knapsack01(int[] weights, int[] values, int capacity) {
        if (capacity <= 0 || weights == null || values == null
                || weights.length == 0 || weights.length != values.length) {
            return new KnapsackResult(0, new ArrayList<>());
        }
        int n = weights.length;
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i = 1; i <= n; i++) {
            int w = weights[i - 1];
            int val = values[i - 1];
            if (w < 0) {
                throw new IllegalArgumentException("Item weight cannot be negative: " + w);
            }
            for (int c = 0; c <= capacity; c++) {
                dp[i][c] = dp[i - 1][c];
                if (w <= c) {
                    dp[i][c] = Math.max(dp[i][c], dp[i - 1][c - w] + val);
                }
            }
        }

        List<Integer> selected = new ArrayList<>();
        int c = capacity;
        for (int i = n; i >= 1; i--) {
            if (dp[i][c] != dp[i - 1][c]) {
                selected.add(i - 1);
                c -= weights[i - 1];
            }
        }
        Collections.reverse(selected);
        return new KnapsackResult(dp[n][capacity], selected);
    }

    /**
     * Computes the minimum scalar multiplications needed to multiply a chain of matrices
     * with dimensions {@code dims} (length {@code n + 1}) and reconstructs the optimal parenthesization.
     *
     * <p>Time Complexity: O(n^3), Space Complexity: O(n^2)
     *
     * @param dims dimension array of length {@code n + 1} (must be {@code >= 2})
     * @return {@link McmResult}
     * @throws IllegalArgumentException if {@code dims} is null or {@code dims.length < 2}
     */
    public static McmResult matrixChainMultiplication(int[] dims) {
        if (dims == null || dims.length < 2) {
            throw new IllegalArgumentException("Dimensions array must have length >= 2.");
        }
        int n = dims.length - 1;
        if (n == 1) {
            return new McmResult(0, "A1");
        }

        int[][] dp = new int[n + 1][n + 1];
        int[][] split = new int[n + 1][n + 1];

        for (int len = 2; len <= n; len++) {
            for (int i = 1; i <= n - len + 1; i++) {
                int j = i + len - 1;
                dp[i][j] = Integer.MAX_VALUE;
                for (int k = i; k < j; k++) {
                    int cost = dp[i][k] + dp[k + 1][j] + dims[i - 1] * dims[k] * dims[j];
                    if (cost < dp[i][j]) {
                        dp[i][j] = cost;
                        split[i][j] = k;
                    }
                }
            }
        }

        StringBuilder expr = new StringBuilder();
        buildMcmParenthesization(split, 1, n, expr);
        return new McmResult(dp[1][n], expr.toString());
    }

    private static void buildMcmParenthesization(int[][] split, int i, int j, StringBuilder out) {
        if (i == j) {
            out.append("A").append(i);
            return;
        }
        out.append("(");
        buildMcmParenthesization(split, i, split[i][j], out);
        buildMcmParenthesization(split, split[i][j] + 1, j, out);
        out.append(")");
    }

    /**
     * Computes the number of distinct ways to climb {@code n} stairs taking 1 or 2 steps
     * at a time using space-optimized bottom-up DP.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param n number of stairs ({@code 0 <= n <= 91})
     * @return number of distinct ways
     * @throws IllegalArgumentException if {@code n < 0 || n > 91}
     */
    public static long climbingStairs(int n) {
        if (n < 0 || n > 91) {
            throw new IllegalArgumentException("Stair count n must be in [0, 91]: " + n);
        }
        if (n <= 1) {
            return 1L;
        }
        long prev2 = 1L;
        long prev1 = 1L;
        for (int i = 2; i <= n; i++) {
            long curr = prev1 + prev2;
            prev2 = prev1;
            prev1 = curr;
        }
        return prev1;
    }

    /**
     * Computes the minimum top-to-bottom path sum in a triangle using 1D bottom-up DP
     * without mutating {@code triangle}.
     *
     * <p>Time Complexity: O(R^2), Space Complexity: O(R)
     *
     * @param triangle ragged 2D triangle array
     * @return minimum path sum
     * @throws IllegalArgumentException if {@code triangle} is null or empty
     */
    public static int minSumTriangle(int[][] triangle) {
        if (triangle == null || triangle.length == 0 || triangle[0] == null || triangle[0].length == 0) {
            throw new IllegalArgumentException("Triangle cannot be null or empty.");
        }
        int rows = triangle.length;
        int[] dp = triangle[rows - 1].clone();

        for (int r = rows - 2; r >= 0; r--) {
            for (int c = 0; c < triangle[r].length; c++) {
                dp[c] = triangle[r][c] + Math.min(dp[c], dp[c + 1]);
            }
        }
        return dp[0];
    }

    /**
     * Computes the minimum number of perfect squares ({@code 1, 4, 9, ...}) that sum to {@code n}.
     *
     * <p>Time Complexity: O(n * sqrt(n)), Space Complexity: O(n)
     *
     * @param n non-negative target integer
     * @return minimum count of perfect squares
     * @throws IllegalArgumentException if {@code n < 0}
     */
    public static int minPerfectSquares(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n cannot be negative: " + n);
        }
        int[] dp = new int[n + 1];
        Arrays.fill(dp, Integer.MAX_VALUE);
        dp[0] = 0;

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j * j <= i; j++) {
                dp[i] = Math.min(dp[i], dp[i - j * j] + 1);
            }
        }
        return dp[n];
    }

    /**
     * Computes both the minimum number of coins ({@code -1} if impossible) and the
     * total number of unique combinations to make {@code amount}.
     *
     * <p>Time Complexity: O(n * amount), Space Complexity: O(amount)
     *
     * @param coins  positive coin denominations
     * @param amount non-negative target amount
     * @return {@link CoinChangeResult}
     * @throws IllegalArgumentException if {@code amount < 0}
     */
    public static CoinChangeResult coinChange(int[] coins, int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative: " + amount);
        }
        if (amount == 0) {
            return new CoinChangeResult(0, 1L);
        }
        if (coins == null || coins.length == 0) {
            return new CoinChangeResult(-1, 0L);
        }

        int inf = amount + 1;
        int[] minDp = new int[amount + 1];
        Arrays.fill(minDp, inf);
        minDp[0] = 0;

        long[] waysDp = new long[amount + 1];
        waysDp[0] = 1L;

        for (int coin : coins) {
            if (coin <= 0) {
                continue;
            }
            for (int a = coin; a <= amount; a++) {
                if (minDp[a - coin] != inf) {
                    minDp[a] = Math.min(minDp[a], minDp[a - coin] + 1);
                }
                waysDp[a] += waysDp[a - coin];
            }
        }

        int minCoins = (minDp[amount] >= inf) ? -1 : minDp[amount];
        return new CoinChangeResult(minCoins, waysDp[amount]);
    }

    /**
     * Computes Stirling numbers of the second kind {@code S(n, k)} (ways to partition
     * {@code n} elements into {@code k} non-empty subsets) and the Bell number {@code B(n)}.
     *
     * <p>Time Complexity: O(n^2), Space Complexity: O(n^2)
     *
     * @param n set size ({@code 0 <= n <= 20})
     * @param k number of non-empty subsets
     * @return {@link PartitionResult}
     * @throws IllegalArgumentException if {@code n < 0 || n > 20}
     */
    public static PartitionResult waysToPartitionSet(int n, int k) {
        if (n < 0 || n > 20) {
            throw new IllegalArgumentException("n must be in [0, 20] to prevent Bell number overflow: " + n);
        }
        long[][] s = new long[n + 1][n + 1];
        s[0][0] = 1L;
        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= i; j++) {
                s[i][j] = j * s[i - 1][j] + s[i - 1][j - 1];
            }
        }
        long bell = 0L;
        for (int j = 0; j <= n; j++) {
            bell += s[n][j];
        }
        long stirling = (k >= 0 && k <= n) ? s[n][k] : 0L;
        return new PartitionResult(stirling, bell);
    }

    /**
     * Computes the minimum cost path from {@code (0, 0)} to {@code (R - 1, C - 1)}
     * moving right, down, or diagonally down-right without mutating {@code grid}.
     *
     * <p>Time Complexity: O(R * C), Space Complexity: O(R * C)
     *
     * @param grid non-empty rectangular cost matrix
     * @return minimum path cost
     * @throws IllegalArgumentException if {@code grid} is null or empty
     */
    public static int minCostPath(int[][] grid) {
        if (grid == null || grid.length == 0 || grid[0] == null || grid[0].length == 0) {
            throw new IllegalArgumentException("Grid cannot be null or empty.");
        }
        int rows = grid.length;
        int cols = grid[0].length;
        int[][] dp = new int[rows][cols];
        dp[0][0] = grid[0][0];

        for (int r = 1; r < rows; r++) {
            dp[r][0] = dp[r - 1][0] + grid[r][0];
        }
        for (int c = 1; c < cols; c++) {
            dp[0][c] = dp[0][c - 1] + grid[0][c];
        }
        for (int r = 1; r < rows; r++) {
            for (int c = 1; c < cols; c++) {
                dp[r][c] = grid[r][c] + Math.min(dp[r - 1][c - 1], Math.min(dp[r - 1][c], dp[r][c - 1]));
            }
        }
        return dp[rows - 1][cols - 1];
    }
}

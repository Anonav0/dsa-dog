package com.dsa.backtracking;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Pure-Java implementations of all 9 Topic 16 Backtracking Algorithms built from scratch.
 * Includes safety caps on exponential-output problems and non-mutating input handling.
 */
public final class BacktrackingAlgorithms {

    public static final int MAX_SUBSETS = 500;
    public static final int MAX_PERMUTATION_N = 8;

    private BacktrackingAlgorithms() {
    }

    /**
     * Result container for {@link #graphColoring(int[][])}.
     */
    public record GraphColoringResult(int chromaticNumber, int[] colors) {
    }

    /**
     * Result container for {@link #hamiltonianPathAndCycle(int[][])}.
     */
    public record HamiltonianResult(List<Integer> path, List<Integer> cycle) {
    }

    /**
     * Result container for {@link #tugOfWar(int[])}.
     */
    public record TugOfWarResult(List<Integer> subset1, List<Integer> subset2, int minDifference) {
    }

    /**
     * Finds the minimum chromatic number {@code k} ({@code 1..V}) and a valid 1-indexed
     * vertex coloring by iteratively testing {@link #mColoring(int[][], int)}.
     *
     * <p>Time Complexity: O(V * V^V) worst-case, Space Complexity: O(V)
     *
     * @param adjMatrix {@code V x V} undirected adjacency matrix
     * @return {@link GraphColoringResult}, or {@code null} if uncolorable (e.g. self-loop)
     */
    public static GraphColoringResult graphColoring(int[][] adjMatrix) {
        if (adjMatrix == null || adjMatrix.length == 0) {
            return null;
        }
        int v = adjMatrix.length;
        for (int m = 1; m <= v; m++) {
            int[] colors = mColoring(adjMatrix, m);
            if (colors != null) {
                return new GraphColoringResult(m, colors);
            }
        }
        return null;
    }

    /**
     * Determines whether the undirected graph can be colored with at most {@code m}
     * colors so no two adjacent vertices share a color.
     *
     * <p>Time Complexity: O(m^V), Space Complexity: O(V)
     *
     * @param adjMatrix {@code V x V} undirected adjacency matrix
     * @param m         maximum number of colors
     * @return 1-indexed {@code int[] colors} of length {@code V}, or {@code null} if impossible
     */
    public static int[] mColoring(int[][] adjMatrix, int m) {
        if (m <= 0 || adjMatrix == null || adjMatrix.length == 0) {
            return null;
        }
        int v = adjMatrix.length;
        for (int i = 0; i < v; i++) {
            if (adjMatrix[i] == null || adjMatrix[i].length != v || adjMatrix[i][i] != 0) {
                return null; // invalid or self-loop
            }
        }
        int[] colors = new int[v];
        return mColoringBacktrack(adjMatrix, m, 0, colors) ? colors : null;
    }

    private static boolean mColoringBacktrack(int[][] adj, int m, int vertex, int[] colors) {
        int v = adj.length;
        if (vertex == v) {
            return true;
        }
        for (int c = 1; c <= m; c++) {
            if (isSafeColor(adj, vertex, c, colors)) {
                colors[vertex] = c;
                if (mColoringBacktrack(adj, m, vertex + 1, colors)) {
                    return true;
                }
                colors[vertex] = 0;
            }
        }
        return false;
    }

    private static boolean isSafeColor(int[][] adj, int vertex, int color, int[] colors) {
        for (int neighbor = 0; neighbor < adj.length; neighbor++) {
            if (adj[vertex][neighbor] != 0 && colors[neighbor] == color) {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds both a Hamiltonian Path and a Hamiltonian Cycle on {@code adjMatrix}
     * via backtracking.
     *
     * <p>Time Complexity: O(V!), Space Complexity: O(V)
     *
     * @param adjMatrix {@code V x V} adjacency matrix
     * @return {@link HamiltonianResult} with {@code path} and {@code cycle} (empty if absent)
     */
    public static HamiltonianResult hamiltonianPathAndCycle(int[][] adjMatrix) {
        if (adjMatrix == null || adjMatrix.length == 0) {
            return new HamiltonianResult(new ArrayList<>(), new ArrayList<>());
        }
        int v = adjMatrix.length;
        boolean[] visited = new boolean[v];
        List<Integer> pathResult = new ArrayList<>();

        for (int start = 0; start < v; start++) {
            Arrays.fill(visited, false);
            List<Integer> curr = new ArrayList<>();
            visited[start] = true;
            curr.add(start);
            if (hamPathDfs(adjMatrix, start, v, visited, curr)) {
                pathResult = curr;
                break;
            }
        }

        Arrays.fill(visited, false);
        List<Integer> cycleResult = new ArrayList<>();
        visited[0] = true;
        cycleResult.add(0);
        if (hamCycleDfs(adjMatrix, 0, v, visited, cycleResult)) {
            cycleResult.add(0);
        } else {
            cycleResult.clear();
        }
        return new HamiltonianResult(pathResult, cycleResult);
    }

    private static boolean hamPathDfs(int[][] adj, int u, int v, boolean[] visited, List<Integer> path) {
        if (path.size() == v) {
            return true;
        }
        for (int nxt = 0; nxt < v; nxt++) {
            if (adj[u][nxt] != 0 && !visited[nxt]) {
                visited[nxt] = true;
                path.add(nxt);
                if (hamPathDfs(adj, nxt, v, visited, path)) {
                    return true;
                }
                path.remove(path.size() - 1);
                visited[nxt] = false;
            }
        }
        return false;
    }

    private static boolean hamCycleDfs(int[][] adj, int u, int v, boolean[] visited, List<Integer> path) {
        if (path.size() == v) {
            return adj[u][0] != 0;
        }
        for (int nxt = 0; nxt < v; nxt++) {
            if (adj[u][nxt] != 0 && !visited[nxt]) {
                visited[nxt] = true;
                path.add(nxt);
                if (hamCycleDfs(adj, nxt, v, visited, path)) {
                    return true;
                }
                path.remove(path.size() - 1);
                visited[nxt] = false;
            }
        }
        return false;
    }

    /**
     * Finds all subsets of {@code arr} summing to {@code target} (supports negative numbers).
     * Capped at {@value #MAX_SUBSETS} subsets to prevent memory blowup.
     *
     * <p>Time Complexity: O(2^n), Space Complexity: O(n) recursion stack
     *
     * @param arr    input integers
     * @param target target sum
     * @return list of matching subsets
     */
    public static List<List<Integer>> subsetSum(int[] arr, int target) {
        List<List<Integer>> results = new ArrayList<>();
        if (arr == null || arr.length == 0) {
            if (target == 0) {
                results.add(new ArrayList<>());
            }
            return results;
        }
        subsetSumDfs(arr, 0, 0L, target, new ArrayList<>(), results);
        return results;
    }

    private static void subsetSumDfs(
            int[] arr, int idx, long currSum, int target,
            List<Integer> current, List<List<Integer>> results) {
        if (results.size() >= MAX_SUBSETS) {
            return;
        }
        if (idx == arr.length) {
            if (currSum == target) {
                results.add(new ArrayList<>(current));
            }
            return;
        }
        current.add(arr[idx]);
        subsetSumDfs(arr, idx + 1, currSum + arr[idx], target, current, results);
        current.remove(current.size() - 1);

        subsetSumDfs(arr, idx + 1, currSum, target, current, results);
    }

    /**
     * Generates all permutations of a cloned copy of {@code arr} via swap-based backtracking.
     * Capped at {@code arr.length <= 8} to prevent terminal flooding.
     *
     * <p>Time Complexity: O(n * n!), Space Complexity: O(n) recursion stack
     *
     * @param arr input array
     * @return list of all permutations
     * @throws IllegalArgumentException if {@code arr.length > 8}
     */
    public static List<List<Integer>> generatePermutations(int[] arr) {
        List<List<Integer>> results = new ArrayList<>();
        if (arr == null || arr.length == 0) {
            return results;
        }
        if (arr.length > MAX_PERMUTATION_N) {
            throw new IllegalArgumentException(
                    "Permutation generation is capped at n <= " + MAX_PERMUTATION_N
                            + " (got n=" + arr.length + ").");
        }
        int[] copy = arr.clone();
        permuteDfs(copy, 0, results);
        return results;
    }

    private static void permuteDfs(int[] arr, int idx, List<List<Integer>> results) {
        if (idx == arr.length) {
            List<Integer> perm = new ArrayList<>(arr.length);
            for (int v : arr) {
                perm.add(v);
            }
            results.add(perm);
            return;
        }
        for (int i = idx; i < arr.length; i++) {
            swap(arr, idx, i);
            permuteDfs(arr, idx + 1, results);
            swap(arr, idx, i);
        }
    }

    /**
     * Partitions {@code arr} into two disjoint subsets of sizes {@code n / 2} and
     * {@code n - (n / 2)} minimizing {@code |sum(subset1) - sum(subset2)|}.
     *
     * <p>Time Complexity: O(2^n), Space Complexity: O(n)
     *
     * @param arr input integers
     * @return {@link TugOfWarResult}
     */
    public static TugOfWarResult tugOfWar(int[] arr) {
        if (arr == null || arr.length == 0) {
            return new TugOfWarResult(new ArrayList<>(), new ArrayList<>(), 0);
        }
        if (arr.length == 1) {
            List<Integer> s1 = new ArrayList<>();
            s1.add(arr[0]);
            return new TugOfWarResult(s1, new ArrayList<>(), Math.abs(arr[0]));
        }

        int n = arr.length;
        int targetSize = n / 2;
        long totalSum = 0;
        for (int v : arr) {
            totalSum += v;
        }

        boolean[] currPick = new boolean[n];
        boolean[] bestPick = new boolean[n];
        int[] minDiff = {Integer.MAX_VALUE};

        tugDfs(arr, 0, 0, 0L, targetSize, totalSum, currPick, bestPick, minDiff);

        List<Integer> subset1 = new ArrayList<>();
        List<Integer> subset2 = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (bestPick[i]) {
                subset1.add(arr[i]);
            } else {
                subset2.add(arr[i]);
            }
        }
        return new TugOfWarResult(subset1, subset2, minDiff[0]);
    }

    private static void tugDfs(
            int[] arr, int idx, int pickedCount, long pickedSum,
            int targetSize, long totalSum, boolean[] currPick, boolean[] bestPick, int[] minDiff) {
        int n = arr.length;
        if (pickedCount == targetSize) {
            int diff = (int) Math.abs(totalSum - 2L * pickedSum);
            if (diff < minDiff[0]) {
                minDiff[0] = diff;
                System.arraycopy(currPick, 0, bestPick, 0, n);
            }
            return;
        }
        if (idx == n || pickedCount + (n - idx) < targetSize) {
            return;
        }

        currPick[idx] = true;
        tugDfs(arr, idx + 1, pickedCount + 1, pickedSum + arr[idx], targetSize, totalSum, currPick, bestPick, minDiff);
        currPick[idx] = false;

        tugDfs(arr, idx + 1, pickedCount, pickedSum, targetSize, totalSum, currPick, bestPick, minDiff);
    }

    /**
     * Solves the classic 8-Queens problem using {@code O(1)} column and diagonal arrays.
     *
     * <p>Time Complexity: O(N!), Space Complexity: O(N)
     *
     * @return {@code int[8]} where {@code queens[row] = col}
     */
    public static int[] solveEightQueens() {
        return solveNQueens(8);
    }

    /**
     * Finds one valid placement for the {@code N}-Queens problem.
     *
     * <p>Time Complexity: O(N!), Space Complexity: O(N)
     *
     * @param n board size (must be {@code >= 1})
     * @return {@code int[n]} placement, or {@code null} if unsolvable (e.g., {@code n = 2, 3})
     */
    public static int[] solveNQueens(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Board size N must be positive: " + n);
        }
        int[] queens = new int[n];
        boolean[] cols = new boolean[n];
        boolean[] diag1 = new boolean[2 * n];
        boolean[] diag2 = new boolean[2 * n];
        return nQueensDfs(0, n, queens, cols, diag1, diag2) ? queens : null;
    }

    private static boolean nQueensDfs(
            int row, int n, int[] queens,
            boolean[] cols, boolean[] diag1, boolean[] diag2) {
        if (row == n) {
            return true;
        }
        for (int col = 0; col < n; col++) {
            int d1 = row - col + n;
            int d2 = row + col;
            if (!cols[col] && !diag1[d1] && !diag2[d2]) {
                queens[row] = col;
                cols[col] = diag1[d1] = diag2[d2] = true;
                if (nQueensDfs(row + 1, n, queens, cols, diag1, diag2)) {
                    return true;
                }
                cols[col] = diag1[d1] = diag2[d2] = false;
            }
        }
        return false;
    }

    /**
     * Counts all valid solutions for {@code N}-Queens (e.g., {@code 92} for {@code N = 8}).
     *
     * <p>Time Complexity: O(N!), Space Complexity: O(N)
     *
     * @param n board size
     * @return total valid placements
     */
    public static int countNQueensSolutions(int n) {
        if (n <= 0) {
            return 0;
        }
        boolean[] cols = new boolean[n];
        boolean[] diag1 = new boolean[2 * n];
        boolean[] diag2 = new boolean[2 * n];
        int[] count = {0};
        countQueensDfs(0, n, cols, diag1, diag2, count);
        return count[0];
    }

    private static void countQueensDfs(int row, int n, boolean[] cols, boolean[] diag1, boolean[] diag2, int[] count) {
        if (row == n) {
            count[0]++;
            return;
        }
        for (int col = 0; col < n; col++) {
            int d1 = row - col + n;
            int d2 = row + col;
            if (!cols[col] && !diag1[d1] && !diag2[d2]) {
                cols[col] = diag1[d1] = diag2[d2] = true;
                countQueensDfs(row + 1, n, cols, diag1, diag2, count);
                cols[col] = diag1[d1] = diag2[d2] = false;
            }
        }
    }

    /**
     * Prints an ASCII chessboard for an N-Queens solution ({@code Q} and {@code .}).
     *
     * <p>Time Complexity: O(N^2), Space Complexity: O(1)
     *
     * @param queens placement array
     */
    public static void displayBoard(int[] queens) {
        if (queens == null) {
            System.out.println("  No solution exists.");
            return;
        }
        int n = queens.length;
        for (int r = 0; r < n; r++) {
            StringBuilder sb = new StringBuilder("  ");
            for (int c = 0; c < n; c++) {
                sb.append(queens[r] == c ? "Q " : ". ");
            }
            System.out.println(sb);
        }
    }

    /**
     * Solves a {@code 9x9} Sudoku board in-place ({@code 0} denotes empty cell) via backtracking.
     * Validates dimensions, digit ranges, and initial board consistency before solving.
     *
     * <p>Time Complexity: O(9^(emptyCells)) worst-case, Space Complexity: O(emptyCells) stack
     *
     * @param board {@code 9x9} Sudoku grid
     * @return {@code true} if solved in-place, {@code false} if invalid or unsolvable
     */
    public static boolean solveSudoku(int[][] board) {
        if (!isValidInitialSudoku(board)) {
            return false;
        }
        return sudokuBacktrack(board);
    }

    private static boolean isValidInitialSudoku(int[][] board) {
        if (board == null || board.length != 9) {
            return false;
        }
        for (int r = 0; r < 9; r++) {
            if (board[r] == null || board[r].length != 9) {
                return false;
            }
            for (int c = 0; c < 9; c++) {
                int val = board[r][c];
                if (val < 0 || val > 9) {
                    return false;
                }
                if (val != 0) {
                    board[r][c] = 0;
                    boolean ok = isValidPlacement(board, r, c, val);
                    board[r][c] = val;
                    if (!ok) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private static boolean sudokuBacktrack(int[][] board) {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (board[r][c] == 0) {
                    for (int digit = 1; digit <= 9; digit++) {
                        if (isValidPlacement(board, r, c, digit)) {
                            board[r][c] = digit;
                            if (sudokuBacktrack(board)) {
                                return true;
                            }
                            board[r][c] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isValidPlacement(int[][] board, int row, int col, int digit) {
        int boxRow = (row / 3) * 3;
        int boxCol = (col / 3) * 3;
        for (int i = 0; i < 9; i++) {
            if (board[row][i] == digit || board[i][col] == digit) {
                return false;
            }
            if (board[boxRow + i / 3][boxCol + i % 3] == digit) {
                return false;
            }
        }
        return true;
    }

    /**
     * Prints a {@code 9x9} Sudoku grid with {@code 3x3} box dividers.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param board {@code 9x9} grid
     */
    public static void displaySudoku(int[][] board) {
        for (int r = 0; r < 9; r++) {
            if (r > 0 && r % 3 == 0) {
                System.out.println("  ------+-------+------");
            }
            StringBuilder sb = new StringBuilder("  ");
            for (int c = 0; c < 9; c++) {
                if (c > 0 && c % 3 == 0) {
                    sb.append("| ");
                }
                sb.append(board[r][c] == 0 ? ". " : board[r][c] + " ");
            }
            System.out.println(sb);
        }
    }

    /**
     * Removes the minimum number of invalid parentheses to produce all distinct
     * valid strings.
     *
     * <p>Time Complexity: O(2^n) worst-case, Space Complexity: O(n) recursion depth
     *
     * @param s input string containing parentheses and optional letters
     * @return deduplicated list of valid strings
     */
    public static List<String> removeInvalidParentheses(String s) {
        if (s == null) {
            return new ArrayList<>();
        }
        int leftRem = 0;
        int rightRem = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '(') {
                leftRem++;
            } else if (c == ')') {
                if (leftRem > 0) {
                    leftRem--;
                } else {
                    rightRem++;
                }
            }
        }

        Set<String> valid = new LinkedHashSet<>();
        removeParensDfs(s, 0, leftRem, rightRem, 0, new StringBuilder(), valid);
        return new ArrayList<>(valid);
    }

    private static void removeParensDfs(
            String s, int idx, int leftRem, int rightRem, int openBalance,
            StringBuilder path, Set<String> valid) {
        if (idx == s.length()) {
            if (leftRem == 0 && rightRem == 0 && openBalance == 0) {
                valid.add(path.toString());
            }
            return;
        }

        char c = s.charAt(idx);
        int len = path.length();

        if (c == '(' && leftRem > 0) {
            removeParensDfs(s, idx + 1, leftRem - 1, rightRem, openBalance, path, valid);
        } else if (c == ')' && rightRem > 0) {
            removeParensDfs(s, idx + 1, leftRem, rightRem - 1, openBalance, path, valid);
        }

        path.append(c);
        if (c != '(' && c != ')') {
            removeParensDfs(s, idx + 1, leftRem, rightRem, openBalance, path, valid);
        } else if (c == '(') {
            removeParensDfs(s, idx + 1, leftRem, rightRem, openBalance + 1, path, valid);
        } else if (openBalance > 0) {
            removeParensDfs(s, idx + 1, leftRem, rightRem, openBalance - 1, path, valid);
        }
        path.setLength(len);
    }

    private static void swap(int[] arr, int i, int j) {
        int tmp = arr[i];
        arr[i] = arr[j];
        arr[j] = tmp;
    }
}

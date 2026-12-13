package com.dsa.backtracking;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * Interactive CLI module for Topic 16: Backtracking Algorithms (all 9 algorithms)
 * with Tri-Mode execution and live {@link CodeViewer} integration.
 */
public class BacktrackingModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/backtracking/BacktrackingAlgorithms.java";

    @Override
    public String getName() {
        return "Backtracking Algorithms";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 16: BACKTRACKING ALGORITHMS (com.dsa.backtracking)");
            System.out.println("   1. Graph Coloring (Minimum Chromatic Number)");
            System.out.println("   2. m-Coloring Problem");
            System.out.println("   3. Hamiltonian Path & Cycle");
            System.out.println("   4. Subset Sum");
            System.out.println("   5. Permutation Generation");
            System.out.println("   6. Tug of War (Balanced Partition)");
            System.out.println("   7. 8-Queens Problem");
            System.out.println("   8. Sudoku Solver (9x9)");
            System.out.println("   9. Remove Invalid Parentheses");
            System.out.println("  10. Run Full Quick Demo (All 9)");
            System.out.println("  11. View Full BacktrackingAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 11);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleGraphColoring(scanner);
                    case 2 -> shouldPause = handleMColoring(scanner);
                    case 3 -> shouldPause = handleHamiltonian(scanner);
                    case 4 -> shouldPause = handleSubsetSum(scanner);
                    case 5 -> shouldPause = handlePermutations(scanner);
                    case 6 -> shouldPause = handleTugOfWar(scanner);
                    case 7 -> shouldPause = handleEightQueens(scanner);
                    case 8 -> shouldPause = handleSudoku(scanner);
                    case 9 -> shouldPause = handleInvalidParens(scanner);
                    case 10 -> runFullQuickDemo();
                    case 11 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private boolean handleGraphColoring(Scanner scanner) {
        MenuPrinter.printSubHeader("Graph Coloring (Minimum Chromatic Number)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "graphColoring");
            return true;
        }
        int[][] adj = (mode == 1) ? createSampleGraphMatrix() : readAdjMatrix(scanner);
        BacktrackingAlgorithms.GraphColoringResult res = BacktrackingAlgorithms.graphColoring(adj);
        if (res == null) {
            System.out.println("  Graph cannot be colored.");
        } else {
            System.out.println("  Min Chromatic Number = " + res.chromaticNumber());
            System.out.println("  Vertex Colors (1-based): " + Arrays.toString(res.colors()));
        }
        return true;
    }

    private boolean handleMColoring(Scanner scanner) {
        MenuPrinter.printSubHeader("m-Coloring Problem");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "mColoring");
            return true;
        }
        int[][] adj = (mode == 1) ? createSampleGraphMatrix() : readAdjMatrix(scanner);
        int m = (mode == 1) ? 3 : InputHelper.readInt(scanner, "Enter m (number of colors): ");
        int[] colors = BacktrackingAlgorithms.mColoring(adj, m);
        System.out.println(colors != null
                ? "  Solvable with " + m + " colors: " + Arrays.toString(colors)
                : "  Not colorable with " + m + " colors.");
        return true;
    }

    private boolean handleHamiltonian(Scanner scanner) {
        MenuPrinter.printSubHeader("Hamiltonian Path & Cycle");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "hamiltonianPathAndCycle");
            return true;
        }
        int[][] adj = (mode == 1) ? createSampleGraphMatrix() : readAdjMatrix(scanner);
        BacktrackingAlgorithms.HamiltonianResult res = BacktrackingAlgorithms.hamiltonianPathAndCycle(adj);
        System.out.println("  Hamiltonian Path : " + res.path());
        System.out.println("  Hamiltonian Cycle: " + res.cycle());
        return true;
    }

    private boolean handleSubsetSum(Scanner scanner) {
        MenuPrinter.printSubHeader("Subset Sum");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "subsetSum");
            return true;
        }
        int[] arr = (mode == 1) ? new int[]{3, 34, 4, 12, 5, 2} : InputHelper.readIntArray(scanner, "Enter integers: ");
        int target = (mode == 1) ? 9 : InputHelper.readInt(scanner, "Enter target sum: ");
        List<List<Integer>> subsets = BacktrackingAlgorithms.subsetSum(arr, target);
        System.out.println("  Array: " + ArrayOps.format(arr) + ", Target: " + target);
        System.out.println("  Matching Subsets (" + subsets.size() + "): " + subsets);
        if (subsets.size() >= BacktrackingAlgorithms.MAX_SUBSETS) {
            System.out.println("  [!] Output truncated at " + BacktrackingAlgorithms.MAX_SUBSETS + " subsets.");
        }
        return true;
    }

    private boolean handlePermutations(Scanner scanner) {
        MenuPrinter.printSubHeader("Permutation Generation");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "generatePermutations");
            return true;
        }
        int[] arr = (mode == 1) ? new int[]{1, 2, 3} : InputHelper.readIntArray(scanner, "Enter integers (n <= 8): ");
        List<List<Integer>> perms = BacktrackingAlgorithms.generatePermutations(arr);
        System.out.println("  Total Permutations: " + perms.size());
        System.out.println("  " + perms);
        return true;
    }

    private boolean handleTugOfWar(Scanner scanner) {
        MenuPrinter.printSubHeader("Tug of War (Balanced Partition)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "tugOfWar");
            return true;
        }
        int[] arr = (mode == 1)
                ? new int[]{23, 45, -34, 12, 0, 98, -99, 4, 189, -1, 4}
                : InputHelper.readIntArray(scanner, "Enter integers: ");
        BacktrackingAlgorithms.TugOfWarResult res = BacktrackingAlgorithms.tugOfWar(arr);
        System.out.println("  Subset 1: " + res.subset1());
        System.out.println("  Subset 2: " + res.subset2());
        System.out.println("  Min Difference = " + res.minDifference());
        return true;
    }

    private boolean handleEightQueens(Scanner scanner) {
        MenuPrinter.printSubHeader("8-Queens Problem");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "solveEightQueens");
            CodeViewer.viewMethod(SOURCE_PATH, "solveNQueens");
            return true;
        }
        int n = (mode == 1) ? 8 : InputHelper.readIntInRange(scanner, "Enter board size N (1..12): ", 1, 12);
        int[] queens = BacktrackingAlgorithms.solveNQueens(n);
        if (queens == null) {
            System.out.println("  No solution exists for N = " + n + ".");
        } else {
            BacktrackingAlgorithms.displayBoard(queens);
            if (n <= 10) {
                System.out.println("  Total solutions for N=" + n + ": "
                        + BacktrackingAlgorithms.countNQueensSolutions(n));
            }
        }
        return true;
    }

    private boolean handleSudoku(Scanner scanner) {
        MenuPrinter.printSubHeader("Sudoku Solver (9x9)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "solveSudoku");
            return true;
        }
        int[][] board;
        if (mode == 1) {
            board = createSampleSudoku();
        } else {
            board = new int[9][9];
            System.out.println("  Enter 9 rows of 9 space-separated digits (0 for empty):");
            for (int r = 0; r < 9; r++) {
                int[] row = InputHelper.readIntArray(scanner, "Row " + (r + 1) + ": ");
                if (row.length != 9) {
                    System.out.println("  [!] Please enter exactly 9 digits.");
                    r--;
                    continue;
                }
                board[r] = row;
            }
        }
        System.out.println("  Initial Puzzle:");
        BacktrackingAlgorithms.displaySudoku(board);
        if (BacktrackingAlgorithms.solveSudoku(board)) {
            System.out.println("\n  Solved Sudoku:");
            BacktrackingAlgorithms.displaySudoku(board);
        } else {
            System.out.println("  [!] No valid Sudoku solution exists.");
        }
        return true;
    }

    private boolean handleInvalidParens(Scanner scanner) {
        MenuPrinter.printSubHeader("Remove Invalid Parentheses");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "removeInvalidParentheses");
            return true;
        }
        String s = (mode == 1) ? "(a)())()" : InputHelper.readString(scanner, "Enter string: ");
        System.out.println("  Input : \"" + s + "\"");
        System.out.println("  Valid : " + BacktrackingAlgorithms.removeInvalidParentheses(s));
        return true;
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: All 9 Backtracking Algorithms");

        int[][] adj = createSampleGraphMatrix();
        BacktrackingAlgorithms.GraphColoringResult gc = BacktrackingAlgorithms.graphColoring(adj);
        System.out.println("1. Graph Coloring (min k)    -> k=" + gc.chromaticNumber() + ", colors=" + Arrays.toString(gc.colors()));
        System.out.println("2. m-Coloring (m=2)          -> " + Arrays.toString(BacktrackingAlgorithms.mColoring(adj, 2)));
        BacktrackingAlgorithms.HamiltonianResult ham = BacktrackingAlgorithms.hamiltonianPathAndCycle(adj);
        System.out.println("3. Hamiltonian Path & Cycle  -> path=" + ham.path() + ", cycle=" + ham.cycle());
        System.out.println("4. Subset Sum [3,34,4,12,5,2], target=9 -> "
                + BacktrackingAlgorithms.subsetSum(new int[]{3, 34, 4, 12, 5, 2}, 9));
        System.out.println("5. Permutations [1, 2, 3]    -> " + BacktrackingAlgorithms.generatePermutations(new int[]{1, 2, 3}));
        BacktrackingAlgorithms.TugOfWarResult tow = BacktrackingAlgorithms.tugOfWar(new int[]{3, 4, 5, -3, 100, 1, 89, 54, 23, 20});
        System.out.println("6. Tug of War                -> s1=" + tow.subset1() + ", s2=" + tow.subset2()
                + ", diff=" + tow.minDifference());

        System.out.println("\n7. 8-Queens Solution (92 total):");
        BacktrackingAlgorithms.displayBoard(BacktrackingAlgorithms.solveEightQueens());

        System.out.println("\n8. Solved 9x9 Sudoku:");
        int[][] board = createSampleSudoku();
        BacktrackingAlgorithms.solveSudoku(board);
        BacktrackingAlgorithms.displaySudoku(board);

        System.out.println("\n9. Remove Invalid Parentheses \"(a)())()\" -> "
                + BacktrackingAlgorithms.removeInvalidParentheses("(a)())()"));
    }

    private static int[][] readAdjMatrix(Scanner scanner) {
        int v = InputHelper.readIntInRange(scanner, "Enter vertices (1..12): ", 1, 12);
        int e = InputHelper.readIntInRange(scanner, "Enter undirected edges (0..66): ", 0, 66);
        int[][] adj = new int[v][v];
        for (int i = 0; i < e; i++) {
            int[] pair = InputHelper.readIntArray(scanner, "Edge " + (i + 1) + " (u v): ");
            if (pair.length < 2 || pair[0] < 0 || pair[0] >= v || pair[1] < 0 || pair[1] >= v) {
                System.out.println("  [!] Invalid edge.");
                i--;
                continue;
            }
            adj[pair[0]][pair[1]] = 1;
            adj[pair[1]][pair[0]] = 1;
        }
        return adj;
    }

    private static int[][] createSampleGraphMatrix() {
        return new int[][]{
                {0, 1, 1, 1},
                {1, 0, 1, 0},
                {1, 1, 0, 1},
                {1, 0, 1, 0}
        };
    }

    private static int[][] createSampleSudoku() {
        return new int[][]{
                {5, 3, 0, 0, 7, 0, 0, 0, 0},
                {6, 0, 0, 1, 9, 5, 0, 0, 0},
                {0, 9, 8, 0, 0, 0, 0, 6, 0},
                {8, 0, 0, 0, 6, 0, 0, 0, 3},
                {4, 0, 0, 8, 0, 3, 0, 0, 1},
                {7, 0, 0, 0, 2, 0, 0, 0, 6},
                {0, 6, 0, 0, 0, 0, 2, 8, 0},
                {0, 0, 0, 4, 1, 9, 0, 0, 5},
                {0, 0, 0, 0, 8, 0, 0, 7, 9}
        };
    }
}

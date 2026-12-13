package com.dsa.dp;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Interactive CLI module for Topic 17: Dynamic Programming (all 10 algorithms)
 * with Tri-Mode execution and live {@link CodeViewer} integration.
 */
public class DynamicProgrammingModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/dp/DynamicProgrammingAlgorithms.java";

    @Override
    public String getName() {
        return "Dynamic Programming";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 17: DYNAMIC PROGRAMMING (com.dsa.dp)");
            System.out.println("   1. Fibonacci Sequence");
            System.out.println("   2. Longest Common Subsequence (LCS)");
            System.out.println("   3. 0/1 Knapsack Problem");
            System.out.println("   4. Matrix Chain Multiplication");
            System.out.println("   5. Climbing Stairs");
            System.out.println("   6. Minimum Sum in a Triangle");
            System.out.println("   7. Minimum Perfect Squares");
            System.out.println("   8. Coin Change Problem (Min Coins & Total Ways)");
            System.out.println("   9. Ways to Partition a Set (Stirling & Bell Numbers)");
            System.out.println("  10. Minimum Cost Path in a Grid");
            System.out.println("  11. Run Full Quick Demo (All 10)");
            System.out.println("  12. View Full DynamicProgrammingAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 12);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleFibonacci(scanner);
                    case 2 -> shouldPause = handleLcs(scanner);
                    case 3 -> shouldPause = handleKnapsack(scanner);
                    case 4 -> shouldPause = handleMcm(scanner);
                    case 5 -> shouldPause = handleClimbingStairs(scanner);
                    case 6 -> shouldPause = handleTriangle(scanner);
                    case 7 -> shouldPause = handlePerfectSquares(scanner);
                    case 8 -> shouldPause = handleCoinChange(scanner);
                    case 9 -> shouldPause = handlePartition(scanner);
                    case 10 -> shouldPause = handleMinCostPath(scanner);
                    case 11 -> runFullQuickDemo();
                    case 12 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private boolean handleFibonacci(Scanner scanner) {
        MenuPrinter.printSubHeader("Fibonacci Sequence");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "fibonacci");
            return true;
        }
        int n = (mode == 1) ? 10 : InputHelper.readInt(scanner, "Enter n (0..92): ");
        System.out.println("  F(" + n + ") = " + DynamicProgrammingAlgorithms.fibonacci(n));
        return true;
    }

    private boolean handleLcs(Scanner scanner) {
        MenuPrinter.printSubHeader("Longest Common Subsequence (LCS)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "longestCommonSubsequence");
            return true;
        }
        String s1 = (mode == 1) ? "AGGTAB" : InputHelper.readString(scanner, "Enter first string: ");
        String s2 = (mode == 1) ? "GXTXAYB" : InputHelper.readString(scanner, "Enter second string: ");
        DynamicProgrammingAlgorithms.LcsResult res = DynamicProgrammingAlgorithms.longestCommonSubsequence(s1, s2);
        System.out.println("  LCS Length = " + res.length() + ", Subsequence = \"" + res.subsequence() + "\"");
        return true;
    }

    private boolean handleKnapsack(Scanner scanner) {
        MenuPrinter.printSubHeader("0/1 Knapsack Problem");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "knapsack01");
            return true;
        }
        int[] weights = (mode == 1) ? new int[]{10, 20, 30} : InputHelper.readIntArray(scanner, "Enter weights: ");
        int[] values = (mode == 1) ? new int[]{60, 100, 120} : InputHelper.readIntArray(scanner, "Enter values: ");
        int cap = (mode == 1) ? 50 : InputHelper.readInt(scanner, "Enter capacity: ");
        DynamicProgrammingAlgorithms.KnapsackResult res = DynamicProgrammingAlgorithms.knapsack01(weights, values, cap);
        System.out.println("  Max Value = " + res.maxValue() + ", Selected Indices = " + res.selectedIndices());
        return true;
    }

    private boolean handleMcm(Scanner scanner) {
        MenuPrinter.printSubHeader("Matrix Chain Multiplication");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "matrixChainMultiplication");
            return true;
        }
        int[] dims = (mode == 1)
                ? new int[]{40, 20, 30, 10, 30}
                : InputHelper.readIntArray(scanner, "Enter dimension array (e.g. 40 20 30 10 30): ");
        DynamicProgrammingAlgorithms.McmResult res = DynamicProgrammingAlgorithms.matrixChainMultiplication(dims);
        System.out.println("  Dims: " + ArrayOps.format(dims));
        System.out.println("  Min Multiplications = " + res.minMultiplications()
                + ", Parenthesization = " + res.optimalParenthesization());
        return true;
    }

    private boolean handleClimbingStairs(Scanner scanner) {
        MenuPrinter.printSubHeader("Climbing Stairs (1 or 2 Steps)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "climbingStairs");
            return true;
        }
        int n = (mode == 1) ? 5 : InputHelper.readInt(scanner, "Enter stairs n (0..91): ");
        System.out.println("  Ways to climb " + n + " stairs = " + DynamicProgrammingAlgorithms.climbingStairs(n));
        return true;
    }

    private boolean handleTriangle(Scanner scanner) {
        MenuPrinter.printSubHeader("Minimum Sum in a Triangle");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "minSumTriangle");
            return true;
        }
        int[][] tri;
        if (mode == 1) {
            tri = new int[][]{{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}};
        } else {
            int rows = InputHelper.readIntInRange(scanner, "Enter rows (1..15): ", 1, 15);
            tri = new int[rows][];
            for (int r = 0; r < rows; r++) {
                int[] row = InputHelper.readIntArray(scanner, "Row " + (r + 1) + " (" + (r + 1) + " ints): ");
                if (row.length != r + 1) {
                    System.out.println("  [!] Expected " + (r + 1) + " integers.");
                    r--;
                    continue;
                }
                tri[r] = row;
            }
        }
        System.out.println("  Minimum Triangle Sum = " + DynamicProgrammingAlgorithms.minSumTriangle(tri));
        return true;
    }

    private boolean handlePerfectSquares(Scanner scanner) {
        MenuPrinter.printSubHeader("Minimum Perfect Squares");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "minPerfectSquares");
            return true;
        }
        int n = (mode == 1) ? 12 : InputHelper.readInt(scanner, "Enter n (>= 0): ");
        System.out.println("  minPerfectSquares(" + n + ") = " + DynamicProgrammingAlgorithms.minPerfectSquares(n));
        return true;
    }

    private boolean handleCoinChange(Scanner scanner) {
        MenuPrinter.printSubHeader("Coin Change (Min Coins & Total Ways)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "coinChange");
            return true;
        }
        int[] coins = (mode == 1) ? new int[]{1, 2, 5} : InputHelper.readIntArray(scanner, "Enter coin denominations: ");
        int amount = (mode == 1) ? 11 : InputHelper.readInt(scanner, "Enter amount (>= 0): ");
        DynamicProgrammingAlgorithms.CoinChangeResult res = DynamicProgrammingAlgorithms.coinChange(coins, amount);
        System.out.println("  Coins: " + ArrayOps.format(coins) + ", Amount: " + amount);
        System.out.println("  Min Coins = " + res.minCoins() + ", Total Unique Combinations = " + res.totalWays());
        return true;
    }

    private boolean handlePartition(Scanner scanner) {
        MenuPrinter.printSubHeader("Ways to Partition a Set (Stirling & Bell Numbers)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "waysToPartitionSet");
            return true;
        }
        int n = (mode == 1) ? 4 : InputHelper.readInt(scanner, "Enter n (0..20): ");
        int k = (mode == 1) ? 2 : InputHelper.readInt(scanner, "Enter k (subsets): ");
        DynamicProgrammingAlgorithms.PartitionResult res = DynamicProgrammingAlgorithms.waysToPartitionSet(n, k);
        System.out.println("  S(" + n + ", " + k + ") = " + res.stirlingS_n_k()
                + ", Bell B(" + n + ") = " + res.bellNumber());
        return true;
    }

    private boolean handleMinCostPath(Scanner scanner) {
        MenuPrinter.printSubHeader("Minimum Cost Path in a Grid");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "minCostPath");
            return true;
        }
        int[][] grid;
        if (mode == 1) {
            grid = new int[][]{{1, 2, 3}, {4, 8, 2}, {1, 5, 3}};
        } else {
            int rows = InputHelper.readIntInRange(scanner, "Enter rows (1..15): ", 1, 15);
            int cols = InputHelper.readIntInRange(scanner, "Enter cols (1..15): ", 1, 15);
            grid = new int[rows][cols];
            for (int r = 0; r < rows; r++) {
                int[] row = InputHelper.readIntArray(scanner, "Row " + (r + 1) + " (" + cols + " ints): ");
                if (row.length != cols) {
                    System.out.println("  [!] Expected " + cols + " integers.");
                    r--;
                    continue;
                }
                grid[r] = row;
            }
        }
        System.out.println("  Minimum Cost Path = " + DynamicProgrammingAlgorithms.minCostPath(grid));
        return true;
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: All 10 Dynamic Programming Algorithms");
        System.out.println("   1. Fibonacci(10)            -> " + DynamicProgrammingAlgorithms.fibonacci(10));
        System.out.println("   2. LCS(\"AGGTAB\",\"GXTXAYB\") -> "
                + DynamicProgrammingAlgorithms.longestCommonSubsequence("AGGTAB", "GXTXAYB"));
        System.out.println("   3. 0/1 Knapsack (cap=50)    -> "
                + DynamicProgrammingAlgorithms.knapsack01(new int[]{10, 20, 30}, new int[]{60, 100, 120}, 50));
        System.out.println("   4. MCM [40,20,30,10,30]     -> "
                + DynamicProgrammingAlgorithms.matrixChainMultiplication(new int[]{40, 20, 30, 10, 30}));
        System.out.println("   5. Climbing Stairs (5)      -> " + DynamicProgrammingAlgorithms.climbingStairs(5));
        System.out.println("   6. Min Sum Triangle         -> "
                + DynamicProgrammingAlgorithms.minSumTriangle(new int[][]{{2}, {3, 4}, {6, 5, 7}, {4, 1, 8, 3}}));
        System.out.println("   7. Min Perfect Squares (12) -> " + DynamicProgrammingAlgorithms.minPerfectSquares(12));
        System.out.println("   8. Coin Change ([1,2,5],11) -> "
                + DynamicProgrammingAlgorithms.coinChange(new int[]{1, 2, 5}, 11));
        System.out.println("   9. Partition Set (n=4, k=2) -> "
                + DynamicProgrammingAlgorithms.waysToPartitionSet(4, 2));
        System.out.println("  10. Min Cost Path (3x3)      -> "
                + DynamicProgrammingAlgorithms.minCostPath(new int[][]{{1, 2, 3}, {4, 8, 2}, {1, 5, 3}}));
    }
}

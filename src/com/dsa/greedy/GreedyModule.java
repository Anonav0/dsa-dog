package com.dsa.greedy;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Arrays;
import java.util.Scanner;

/**
 * Interactive CLI module for Topic 15: Greedy Algorithms (all 10 algorithms)
 * with Tri-Mode execution and live {@link CodeViewer} integration.
 */
public class GreedyModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/greedy/GreedyAlgorithms.java";

    @Override
    public String getName() {
        return "Greedy Algorithms";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 15: GREEDY ALGORITHMS (com.dsa.greedy)");
            System.out.println("   1. Greedy Coin Change");
            System.out.println("   2. Activity Selection");
            System.out.println("   3. Fractional Knapsack");
            System.out.println("   4. Huffman Coding");
            System.out.println("   5. Minimum Platforms Required");
            System.out.println("   6. Maximum Trains for Stoppage");
            System.out.println("   7. Job Sequencing with Deadlines");
            System.out.println("   8. Minimum Cost to Connect n Ropes");
            System.out.println("   9. Buy Maximum Stocks on i-th Day");
            System.out.println("  10. Smallest Subset with Greater Sum");
            System.out.println("  11. Run Full Quick Demo (All 10)");
            System.out.println("  12. View Full GreedyAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 12);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleCoinChange(scanner);
                    case 2 -> shouldPause = handleActivitySelection(scanner);
                    case 3 -> shouldPause = handleFractionalKnapsack(scanner);
                    case 4 -> shouldPause = handleHuffman(scanner);
                    case 5 -> shouldPause = handleMinPlatforms(scanner);
                    case 6 -> shouldPause = handleMaxTrains(scanner);
                    case 7 -> shouldPause = handleJobSequencing(scanner);
                    case 8 -> shouldPause = handleConnectRopes(scanner);
                    case 9 -> shouldPause = handleMaxStocks(scanner);
                    case 10 -> shouldPause = handleSmallestSubset(scanner);
                    case 11 -> runFullQuickDemo();
                    case 12 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private boolean handleCoinChange(Scanner scanner) {
        MenuPrinter.printSubHeader("Greedy Coin Change");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "greedyCoinChange");
            return true;
        }
        int[] coins = (mode == 1)
                ? new int[]{1, 2, 5, 10, 20, 50, 100}
                : InputHelper.readIntArray(scanner, "Enter coin denominations: ");
        int amount = (mode == 1) ? 93 : InputHelper.readInt(scanner, "Enter target amount: ");
        System.out.println("  Coins : " + ArrayOps.format(coins) + ", Amount: " + amount);
        System.out.println("  Chosen: " + GreedyAlgorithms.greedyCoinChange(coins, amount));
        System.out.println("  (Note: Greedy is optimal for canonical systems; non-canonical coins may need DP.)");
        return true;
    }

    private boolean handleActivitySelection(Scanner scanner) {
        MenuPrinter.printSubHeader("Activity Selection");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "activitySelection");
            return true;
        }
        int[] start = (mode == 1) ? new int[]{1, 3, 0, 5, 8, 5} : InputHelper.readIntArray(scanner, "Enter start times: ");
        int[] end = (mode == 1) ? new int[]{2, 4, 6, 7, 9, 9} : InputHelper.readIntArray(scanner, "Enter end times: ");
        System.out.println("  Selected activity indices: " + GreedyAlgorithms.activitySelection(start, end));
        return true;
    }

    private boolean handleFractionalKnapsack(Scanner scanner) {
        MenuPrinter.printSubHeader("Fractional Knapsack");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "fractionalKnapsack");
            return true;
        }
        int[] weights = (mode == 1) ? new int[]{10, 20, 30} : InputHelper.readIntArray(scanner, "Enter weights: ");
        int[] values = (mode == 1) ? new int[]{60, 100, 120} : InputHelper.readIntArray(scanner, "Enter values: ");
        int cap = (mode == 1) ? 50 : InputHelper.readInt(scanner, "Enter capacity: ");
        System.out.printf("  Max Knapsack Value (cap=%d) = %.2f%n",
                cap, GreedyAlgorithms.fractionalKnapsack(weights, values, cap));
        return true;
    }

    private boolean handleHuffman(Scanner scanner) {
        MenuPrinter.printSubHeader("Huffman Coding");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "huffmanCoding");
            return true;
        }
        char[] chars;
        int[] freqs;
        if (mode == 1) {
            chars = new char[]{'a', 'b', 'c', 'd', 'e', 'f'};
            freqs = new int[]{5, 9, 12, 13, 16, 45};
        } else {
            String s = InputHelper.readString(scanner, "Enter distinct characters (no spaces, e.g. abcde): ");
            chars = s.toCharArray();
            freqs = InputHelper.readIntArray(scanner, "Enter " + chars.length + " frequencies: ");
        }
        System.out.println("  Huffman Codes: " + GreedyAlgorithms.huffmanCoding(chars, freqs));
        return true;
    }

    private boolean handleMinPlatforms(Scanner scanner) {
        MenuPrinter.printSubHeader("Minimum Platforms Required");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "minimumPlatforms");
            return true;
        }
        int[] arr = (mode == 1) ? new int[]{900, 940, 950, 1100, 1500, 1800}
                : InputHelper.readIntArray(scanner, "Enter arrival times (e.g. 900 940): ");
        int[] dep = (mode == 1) ? new int[]{910, 1200, 1120, 1130, 1900, 2000}
                : InputHelper.readIntArray(scanner, "Enter departure times: ");
        System.out.println("  Minimum Platforms Required = " + GreedyAlgorithms.minimumPlatforms(arr, dep));
        return true;
    }

    private boolean handleMaxTrains(Scanner scanner) {
        MenuPrinter.printSubHeader("Maximum Trains for Stoppage");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "maximumTrains");
            return true;
        }
        int[][] trains;
        int platforms;
        if (mode == 1) {
            platforms = 3;
            trains = new int[][]{
                    {1000, 1030, 1}, {1010, 1020, 1}, {1025, 1040, 1},
                    {1130, 1145, 2}, {1130, 1140, 3}, {1150, 1200, 3}
            };
        } else {
            platforms = InputHelper.readIntInRange(scanner, "Enter number of platforms (1..20): ", 1, 20);
            int n = InputHelper.readIntInRange(scanner, "Enter number of trains (0..50): ", 0, 50);
            trains = new int[n][3];
            for (int i = 0; i < n; i++) {
                int[] row = InputHelper.readIntArray(scanner, "Train " + (i + 1) + " (arrival departure platform): ");
                if (row.length < 3) {
                    i--;
                    continue;
                }
                trains[i] = row;
            }
        }
        System.out.println("  Maximum Trains Accommodated = " + GreedyAlgorithms.maximumTrains(trains, platforms));
        return true;
    }

    private boolean handleJobSequencing(Scanner scanner) {
        MenuPrinter.printSubHeader("Job Sequencing with Deadlines");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "jobSequencing");
            return true;
        }
        char[] ids;
        int[] deadlines;
        int[] profits;
        if (mode == 1) {
            ids = new char[]{'a', 'b', 'c', 'd', 'e'};
            deadlines = new int[]{2, 1, 2, 1, 3};
            profits = new int[]{100, 19, 27, 25, 15};
        } else {
            String s = InputHelper.readString(scanner, "Enter job IDs (single string, e.g. abcde): ");
            ids = s.toCharArray();
            deadlines = InputHelper.readIntArray(scanner, "Enter " + ids.length + " deadlines: ");
            profits = InputHelper.readIntArray(scanner, "Enter " + ids.length + " profits: ");
        }
        GreedyAlgorithms.JobResult res = GreedyAlgorithms.jobSequencing(ids, deadlines, profits);
        System.out.println("  Scheduled Jobs: " + res.scheduledJobs() + " | Total Profit: " + res.totalProfit());
        return true;
    }

    private boolean handleConnectRopes(Scanner scanner) {
        MenuPrinter.printSubHeader("Minimum Cost to Connect n Ropes");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "minCostConnectRopes");
            return true;
        }
        int[] ropes = (mode == 1) ? new int[]{4, 3, 2, 6} : InputHelper.readIntArray(scanner, "Enter rope lengths: ");
        System.out.println("  Ropes: " + ArrayOps.format(ropes));
        System.out.println("  Min Cost = " + GreedyAlgorithms.minCostConnectRopes(ropes));
        return true;
    }

    private boolean handleMaxStocks(Scanner scanner) {
        MenuPrinter.printSubHeader("Buy Maximum Stocks on i-th Day");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "buyMaximumStocks");
            return true;
        }
        int[] prices = (mode == 1) ? new int[]{10, 7, 19} : InputHelper.readIntArray(scanner, "Enter daily prices: ");
        int budget = (mode == 1) ? 45 : InputHelper.readInt(scanner, "Enter budget: ");
        System.out.println("  Max Stocks Bought = " + GreedyAlgorithms.buyMaximumStocks(prices, budget));
        return true;
    }

    private boolean handleSmallestSubset(Scanner scanner) {
        MenuPrinter.printSubHeader("Smallest Subset with Greater Sum");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "smallestSubsetGreaterSum");
            return true;
        }
        int[] arr = (mode == 1) ? new int[]{3, 1, 7, 1} : InputHelper.readIntArray(scanner, "Enter array: ");
        System.out.println("  Input : " + ArrayOps.format(arr));
        System.out.println("  Subset: " + GreedyAlgorithms.smallestSubsetGreaterSum(arr));
        return true;
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: All 10 Greedy Algorithms");
        System.out.println("   1. Coin Change (93)          -> "
                + GreedyAlgorithms.greedyCoinChange(new int[]{1, 2, 5, 10, 20, 50, 100}, 93));
        System.out.println("   2. Activity Selection        -> "
                + GreedyAlgorithms.activitySelection(new int[]{1, 3, 0, 5, 8, 5}, new int[]{2, 4, 6, 7, 9, 9}));
        System.out.printf("   3. Fractional Knapsack (50)  -> %.2f%n",
                GreedyAlgorithms.fractionalKnapsack(new int[]{10, 20, 30}, new int[]{60, 100, 120}, 50));
        System.out.println("   4. Huffman Coding            -> "
                + GreedyAlgorithms.huffmanCoding(new char[]{'a', 'b', 'c', 'd', 'e', 'f'}, new int[]{5, 9, 12, 13, 16, 45}));
        System.out.println("   5. Minimum Platforms         -> "
                + GreedyAlgorithms.minimumPlatforms(new int[]{900, 940, 950, 1100, 1500, 1800},
                new int[]{910, 1200, 1120, 1130, 1900, 2000}));
        System.out.println("   6. Maximum Trains (3 plat.)  -> "
                + GreedyAlgorithms.maximumTrains(new int[][]{
                        {1000, 1030, 1}, {1010, 1020, 1}, {1025, 1040, 1},
                        {1130, 1145, 2}, {1130, 1140, 3}, {1150, 1200, 3}}, 3));
        GreedyAlgorithms.JobResult jobs = GreedyAlgorithms.jobSequencing(
                new char[]{'a', 'b', 'c', 'd', 'e'}, new int[]{2, 1, 2, 1, 3}, new int[]{100, 19, 27, 25, 15});
        System.out.println("   7. Job Sequencing            -> " + jobs.scheduledJobs() + " (profit=" + jobs.totalProfit() + ")");
        System.out.println("   8. Connect Ropes [4,3,2,6]   -> " + GreedyAlgorithms.minCostConnectRopes(new int[]{4, 3, 2, 6}));
        System.out.println("   9. Buy Max Stocks [10,7,19]  -> " + GreedyAlgorithms.buyMaximumStocks(new int[]{10, 7, 19}, 45));
        System.out.println("  10. Smallest Subset [3,1,7,1] -> "
                + GreedyAlgorithms.smallestSubsetGreaterSum(new int[]{3, 1, 7, 1})
                + " (input unchanged: " + Arrays.toString(new int[]{3, 1, 7, 1}) + ")");
    }
}

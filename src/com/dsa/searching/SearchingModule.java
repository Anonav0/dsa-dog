package com.dsa.searching;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Interactive CLI module for Topic 13: Searching Algorithms, featuring Tri-Mode
 * execution, {@link CodeViewer}, and side-by-side execution time comparison.
 */
public class SearchingModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/searching/SearchAlgorithms.java";

    @FunctionalInterface
    private interface SearchFn {
        int search(int[] arr, int target);
    }

    private record AlgorithmSpec(String label, String methodName, boolean requiresSorted, SearchFn fn) {
    }

    private static final AlgorithmSpec[] ALGORITHMS = {
            new AlgorithmSpec("Linear Search", "linearSearch", false, SearchAlgorithms::linearSearch),
            new AlgorithmSpec("Jump Search", "jumpSearch", true, SearchAlgorithms::jumpSearch),
            new AlgorithmSpec("Binary Search", "binarySearch", true, SearchAlgorithms::binarySearch),
            new AlgorithmSpec("Interpolation Search", "interpolationSearch", true, SearchAlgorithms::interpolationSearch),
            new AlgorithmSpec("Exponential Search", "exponentialSearch", true, SearchAlgorithms::exponentialSearch),
            new AlgorithmSpec("Ternary Search", "ternarySearch", true, SearchAlgorithms::ternarySearch)
    };

    @Override
    public String getName() {
        return "Searching Algorithms";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 13: SEARCHING ALGORITHMS (com.dsa.searching)");
            for (int i = 0; i < ALGORITHMS.length; i++) {
                System.out.printf("   %d. %s%n", i + 1, ALGORITHMS[i].label());
            }
            System.out.println("   7. Side-by-Side Execution Time Comparison");
            System.out.println("   8. View Full SearchAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 8);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            if (choice >= 1 && choice <= 6) {
                shouldPause = handleAlgorithm(scanner, ALGORITHMS[choice - 1]);
            } else if (choice == 7) {
                runSideBySideComparison();
            } else if (choice == 8) {
                CodeViewer.viewFile(SOURCE_PATH);
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private boolean handleAlgorithm(Scanner scanner, AlgorithmSpec spec) {
        MenuPrinter.printSubHeader(spec.label());
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, spec.methodName());
            return true;
        }

        if (mode == 1) {
            int[] sample = spec.requiresSorted()
                    ? new int[]{4, 10, 16, 22, 28, 34, 40, 46, 52, 58}
                    : new int[]{28, 4, 46, 10, 58, 16, 34, 22};
            int foundTarget = 34;
            int missingTarget = 99;
            System.out.println("  Sample Array: " + ArrayOps.format(sample));
            System.out.println("  Search " + foundTarget + " -> index " + spec.fn().search(sample, foundTarget));
            System.out.println("  Search " + missingTarget + " -> index " + spec.fn().search(sample, missingTarget));
            return true;
        }

        int[] arr = InputHelper.readIntArray(scanner, "Enter array (space-separated integers): ");
        if (spec.requiresSorted() && !SearchAlgorithms.isSorted(arr)) {
            System.out.println("  [!] " + spec.label() + " requires a sorted array. Auto-sorting a copy...");
            arr = SearchAlgorithms.sortCopy(arr);
            System.out.println("  Sorted Array: " + ArrayOps.format(arr));
        }
        int target = InputHelper.readInt(scanner, "Enter target integer: ");
        int idx = spec.fn().search(arr, target);
        System.out.println(idx >= 0
                ? "  Found " + target + " at index " + idx + "."
                : "  " + target + " not found (-1).");
        return true;
    }

    private void runSideBySideComparison() {
        MenuPrinter.printSubHeader("Side-by-Side Comparison (100,000 Sorted Uniform Elements)");
        int size = 100_000;
        int[] data = new int[size];
        for (int i = 0; i < size; i++) {
            data[i] = i * 3;
        }
        int target = 234_567; // index 78,189

        System.out.println("  Array Size: " + size + " | Target: " + target);
        MenuPrinter.printDivider();
        System.out.printf("  %-22s | %-11s | %s%n", "Algorithm", "Found Index", "Time (ns)");
        MenuPrinter.printDivider();

        for (AlgorithmSpec spec : ALGORITHMS) {
            long start = System.nanoTime();
            int idx = spec.fn().search(data, target);
            long elapsed = System.nanoTime() - start;
            System.out.printf("  %-22s | %-11d | %,d ns%n", spec.label(), idx, elapsed);
        }
    }
}

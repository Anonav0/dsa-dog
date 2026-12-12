package com.dsa.sorting;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Random;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Unified interactive CLI module for Topic 14: Sorting Algorithms (all 27 algorithms),
 * featuring Tri-Mode execution, {@link CodeViewer}, and a side-by-side benchmark.
 */
public class SortingModule implements DsaModule {

    private static final String CORE_SOURCE = "src/com/dsa/sorting/CoreSorts.java";
    private static final String ADV_SOURCE = "src/com/dsa/sorting/AdvancedSorts.java";
    private static final String SPEC_SOURCE = "src/com/dsa/sorting/SpecializedSorts.java";

    private record SortSpec(String label, String methodName, String sourcePath, Consumer<int[]> fn) {
    }

    private static final SortSpec[] CORE_SORTS = {
            new SortSpec("Bubble Sort", "bubbleSort", CORE_SOURCE, CoreSorts::bubbleSort),
            new SortSpec("Selection Sort", "selectionSort", CORE_SOURCE, CoreSorts::selectionSort),
            new SortSpec("Insertion Sort", "insertionSort", CORE_SOURCE, CoreSorts::insertionSort),
            new SortSpec("Merge Sort", "mergeSort", CORE_SOURCE, CoreSorts::mergeSort),
            new SortSpec("Quick Sort", "quickSort", CORE_SOURCE, CoreSorts::quickSort)
    };

    private static final SortSpec[] ADVANCED_SORTS = {
            new SortSpec("Binary Insertion Sort", "binaryInsertionSort", ADV_SOURCE, AdvancedSorts::binaryInsertionSort),
            new SortSpec("3-Way Merge Sort", "threeWayMergeSort", ADV_SOURCE, AdvancedSorts::threeWayMergeSort),
            new SortSpec("3-Way Quick Sort", "threeWayQuickSort", ADV_SOURCE, AdvancedSorts::threeWayQuickSort),
            new SortSpec("Counting Sort", "countingSort", ADV_SOURCE, AdvancedSorts::countingSort),
            new SortSpec("Radix Sort", "radixSort", ADV_SOURCE, AdvancedSorts::radixSort),
            new SortSpec("Bucket Sort", "bucketSort", ADV_SOURCE, AdvancedSorts::bucketSort),
            new SortSpec("Heap Sort", "heapSort", ADV_SOURCE, AdvancedSorts::heapSort),
            new SortSpec("Shell Sort", "shellSort", ADV_SOURCE, AdvancedSorts::shellSort),
            new SortSpec("Tim Sort", "timSort", ADV_SOURCE, AdvancedSorts::timSort),
            new SortSpec("Tree Sort", "treeSort", ADV_SOURCE, AdvancedSorts::treeSort)
    };

    private static final SortSpec[] SPECIALIZED_SORTS = {
            new SortSpec("Odd-Even Sort", "oddEvenSort", SPEC_SOURCE, SpecializedSorts::oddEvenSort),
            new SortSpec("Comb Sort", "combSort", SPEC_SOURCE, SpecializedSorts::combSort),
            new SortSpec("Cocktail Sort", "cocktailSort", SPEC_SOURCE, SpecializedSorts::cocktailSort),
            new SortSpec("Cartesian Sort", "cartesianSort", SPEC_SOURCE, SpecializedSorts::cartesianSort),
            new SortSpec("Pigeonhole Sort", "pigeonholeSort", SPEC_SOURCE, SpecializedSorts::pigeonholeSort),
            new SortSpec("Cycle Sort", "cycleSort", SPEC_SOURCE, SpecializedSorts::cycleSort),
            new SortSpec("Strand Sort", "strandSort", SPEC_SOURCE, SpecializedSorts::strandSort),
            new SortSpec("Pancake Sort", "pancakeSort", SPEC_SOURCE, SpecializedSorts::pancakeSort),
            new SortSpec("Permutation Sort", "permutationSort", SPEC_SOURCE, SpecializedSorts::permutationSort),
            new SortSpec("Gnome Sort", "gnomeSort", SPEC_SOURCE, SpecializedSorts::gnomeSort),
            new SortSpec("Bitonic Sort", "bitonicSort", SPEC_SOURCE, SpecializedSorts::bitonicSort),
            new SortSpec("Sleep Sort", "sleepSort", SPEC_SOURCE, SpecializedSorts::sleepSort)
    };

    @Override
    public String getName() {
        return "Sorting Algorithms";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 14: SORTING ALGORITHMS (com.dsa.sorting)");
            System.out.println("   1. Core Sorting Algorithms (5)");
            System.out.println("   2. Advanced Sorting Algorithms (10)");
            System.out.println("   3. Specialized Sorting Algorithms (12)");
            System.out.println("   4. Side-by-Side Execution Time Benchmark (All 27)");
            System.out.println("   5. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 5);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> runCategoryMenu(scanner, "CORE SORTING ALGORITHMS", CORE_SORTS);
                case 2 -> runCategoryMenu(scanner, "ADVANCED SORTING ALGORITHMS", ADVANCED_SORTS);
                case 3 -> runCategoryMenu(scanner, "SPECIALIZED SORTING ALGORITHMS", SPECIALIZED_SORTS);
                case 4 -> {
                    runBenchmark(scanner);
                    InputHelper.waitForEnter(scanner);
                }
                case 5 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void runCategoryMenu(Scanner scanner, String title, SortSpec[] specs) {
        while (true) {
            MenuPrinter.printHeader(title);
            for (int i = 0; i < specs.length; i++) {
                System.out.printf("  %2d. %s%n", i + 1, specs[i].label());
            }
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an algorithm: ", 0, specs.length);
            if (choice == 0) {
                return;
            }
            if (handleSort(scanner, specs[choice - 1])) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private boolean handleSort(Scanner scanner, SortSpec spec) {
        MenuPrinter.printSubHeader(spec.label());
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(spec.sourcePath(), spec.methodName());
            return true;
        }

        int[] arr;
        if (mode == 1) {
            boolean tinyDemo = spec.methodName().equals("permutationSort") || spec.methodName().equals("sleepSort");
            arr = tinyDemo
                    ? ArrayOps.createArray(9, 3, 7, 1, 5)
                    : ArrayOps.createArray(64, 34, 25, 12, 22, 11, 90);
        } else {
            arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
        }

        System.out.println("  Before: " + ArrayOps.format(arr));
        try {
            spec.fn().accept(arr);
            System.out.println("  After : " + ArrayOps.format(arr));
            System.out.println("  Sorted: " + SpecializedSorts.isSorted(arr));
        } catch (IllegalArgumentException ex) {
            System.out.println("  [!] " + ex.getMessage());
        }
        return true;
    }

    private void runBenchmark(Scanner scanner) {
        MenuPrinter.printSubHeader("Side-by-Side Execution Time Benchmark (All 27 Sorts)");
        System.out.println("   1. 100 Random Integers");
        System.out.println("   2. 1,000 Random Integers");
        System.out.println("   3. 5,000 Random Integers");
        System.out.println("   4. Custom Array");
        System.out.println("   0. Cancel");

        int choice = InputHelper.readIntInRange(scanner, "Choose input preset (0-4): ", 0, 4);
        if (choice == 0) {
            return;
        }

        int[] base;
        if (choice == 4) {
            base = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
        } else {
            int size = switch (choice) {
                case 1 -> 100;
                case 2 -> 1_000;
                default -> 5_000;
            };
            base = new int[size];
            Random rng = new Random(42L);
            for (int i = 0; i < size; i++) {
                base[i] = rng.nextInt(10_000) - 5_000;
            }
        }

        int range = computeRange(base);
        System.out.println("  Input Size: " + base.length + " | Value Range: " + range);
        MenuPrinter.printDivider();
        System.out.printf("  %-24s | %-11s | %s%n", "Algorithm", "Time (ms)", "Status");
        MenuPrinter.printDivider();

        benchmarkGroup(CORE_SORTS, base, range);
        benchmarkGroup(ADVANCED_SORTS, base, range);
        benchmarkGroup(SPECIALIZED_SORTS, base, range);
    }

    private void benchmarkGroup(SortSpec[] group, int[] base, int range) {
        for (SortSpec spec : group) {
            if (spec.methodName().equals("permutationSort") && base.length > 8) {
                System.out.printf("  %-24s | %-11s | %s%n", spec.label(), "-", "SKIPPED (safety cap n<=8)");
                continue;
            }
            if (spec.methodName().equals("sleepSort") && (base.length > 20 || range > 50)) {
                System.out.printf("  %-24s | %-11s | %s%n", spec.label(), "-", "SKIPPED (safety cap)");
                continue;
            }

            int[] clone = ArrayOps.createArray(base);
            long start = System.nanoTime();
            try {
                spec.fn().accept(clone);
                long elapsedNs = System.nanoTime() - start;
                double ms = elapsedNs / 1_000_000.0;
                String status = SpecializedSorts.isSorted(clone) ? "PASS" : "FAIL";
                System.out.printf("  %-24s | %8.3f ms | %s%n", spec.label(), ms, status);
            } catch (IllegalArgumentException ex) {
                System.out.printf("  %-24s | %-11s | %s%n", spec.label(), "-", "SKIPPED (" + ex.getMessage() + ")");
            }
        }
    }

    private int computeRange(int[] arr) {
        if (arr.length == 0) {
            return 0;
        }
        int min = arr[0];
        int max = arr[0];
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < min) {
                min = arr[i];
            }
            if (arr[i] > max) {
                max = arr[i];
            }
        }
        long diff = (long) max - (long) min;
        return diff > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) diff;
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Sorting Source Files");
            System.out.println("   1. CoreSorts.java");
            System.out.println("   2. AdvancedSorts.java");
            System.out.println("   3. SpecializedSorts.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-3): ", 0, 3);
            if (choice == 0) {
                return;
            }
            String path = switch (choice) {
                case 1 -> CORE_SOURCE;
                case 2 -> ADV_SOURCE;
                case 3 -> SPEC_SOURCE;
                default -> null;
            };
            if (path != null) {
                CodeViewer.viewFile(path);
                InputHelper.waitForEnter(scanner);
            }
        }
    }
}

package com.dsa.arrays;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;
import java.util.function.IntPredicate;

/**
 * Interactive CLI module for Topic 1: Arrays.
 */
public class ArrayModule implements DsaModule {

    private static final String OPS_SOURCE = "src/com/dsa/arrays/ArrayOps.java";

    @Override
    public String getName() {
        return "Arrays";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 1: ARRAYS (com.dsa.arrays)");
            System.out.println("   1. Run Full Quick Demo (All 11 Operations)");
            System.out.println("   2. Create Array");
            System.out.println("   3. Iterate Array");
            System.out.println("   4. Get Element");
            System.out.println("   5. Search Element (Linear Search)");
            System.out.println("   6. Insert Element(s)");
            System.out.println("   7. Delete Element(s)");
            System.out.println("   8. Filter Array");
            System.out.println("   9. Fetch Sub-Array");
            System.out.println("  10. Merge Arrays");
            System.out.println("  11. Reverse Array");
            System.out.println("  12. Rotate Array");
            System.out.println("  13. View Full ArrayOps.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 13);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo();
                    case 2 -> shouldPause = handleCreate(scanner);
                    case 3 -> shouldPause = handleIterate(scanner);
                    case 4 -> shouldPause = handleGet(scanner);
                    case 5 -> shouldPause = handleSearch(scanner);
                    case 6 -> shouldPause = handleInsert(scanner);
                    case 7 -> shouldPause = handleDelete(scanner);
                    case 8 -> shouldPause = handleFilter(scanner);
                    case 9 -> shouldPause = handleSubArray(scanner);
                    case 10 -> shouldPause = handleMerge(scanner);
                    case 11 -> shouldPause = handleReverse(scanner);
                    case 12 -> shouldPause = handleRotate(scanner);
                    case 13 -> CodeViewer.viewFile(OPS_SOURCE);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IndexOutOfBoundsException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: All 11 Array Operations");

        // 1. Create
        int[] base = ArrayOps.createArray(10, 20, 30, 40, 50);
        int[] filled = ArrayOps.createArray(4, 7);
        System.out.println("1. Create Array (elements): " + ArrayOps.format(base));
        System.out.println("   Create Array (size=4, default=7): " + ArrayOps.format(filled));

        // 2. Iterate
        System.out.println("\n2. Iterate Array:");
        ArrayOps.iterate(base);

        // 3. Get
        System.out.println("\n3. Get Element at index 2: " + ArrayOps.get(base, 2));

        // 4. Search
        System.out.println("\n4. Linear Search for 40 -> index " + ArrayOps.linearSearch(base, 40));
        System.out.println("   Linear Search for 99 -> index " + ArrayOps.linearSearch(base, 99));

        // 5. Insert
        int[] afterSingleInsert = ArrayOps.insertAt(base, 2, 25);
        System.out.println("\n5. Insert 25 at index 2: " + ArrayOps.format(afterSingleInsert));
        int[] afterMultiInsert = ArrayOps.insertMultipleAt(base, 1, new int[]{12, 15});
        System.out.println("   Insert [12, 15] at index 1: " + ArrayOps.format(afterMultiInsert));

        // 6. Delete
        int[] afterDeleteIdx = ArrayOps.deleteAt(afterSingleInsert, 2);
        System.out.println("\n6. Delete at index 2: " + ArrayOps.format(afterDeleteIdx));
        int[] withDuplicates = ArrayOps.createArray(5, 10, 5, 20, 5, 30);
        System.out.println("   Before deleteByValue(5): " + ArrayOps.format(withDuplicates));
        System.out.println("   After  deleteByValue(5): " + ArrayOps.format(ArrayOps.deleteByValue(withDuplicates, 5)));

        // 7. Filter
        int[] filteredEven = ArrayOps.filter(afterMultiInsert, n -> n % 2 == 0);
        System.out.println("\n7. Filter even elements from " + ArrayOps.format(afterMultiInsert)
                + " -> " + ArrayOps.format(filteredEven));

        // 8. Sub-Array
        int[] slice = ArrayOps.subArray(base, 1, 4);
        System.out.println("\n8. Sub-Array [1, 4) of " + ArrayOps.format(base) + " -> " + ArrayOps.format(slice));

        // 9. Merge
        int[] a = ArrayOps.createArray(1, 4, 7);
        int[] b = ArrayOps.createArray(2, 5, 8);
        System.out.println("\n9. Merge (concatenate) " + ArrayOps.format(a) + " + " + ArrayOps.format(b)
                + " -> " + ArrayOps.format(ArrayOps.merge(a, b)));
        System.out.println("   Merge (sorted)      " + ArrayOps.format(a) + " + " + ArrayOps.format(b)
                + " -> " + ArrayOps.format(ArrayOps.mergeSorted(a, b)));

        // 10. Reverse
        int[] rev = ArrayOps.createArray(base);
        System.out.println("\n10. Before Reverse: " + ArrayOps.format(rev));
        ArrayOps.reverse(rev);
        System.out.println("    After  Reverse: " + ArrayOps.format(rev));

        // 11. Rotate
        int[] rotLeft = ArrayOps.createArray(1, 2, 3, 4, 5);
        System.out.println("\n11. Before Rotate Left by 7 (7 % 5 = 2): " + ArrayOps.format(rotLeft));
        ArrayOps.rotateLeft(rotLeft, 7);
        System.out.println("    After  Rotate Left by 7: " + ArrayOps.format(rotLeft));

        int[] rotRight = ArrayOps.createArray(1, 2, 3, 4, 5);
        System.out.println("    Before Rotate Right by 2: " + ArrayOps.format(rotRight));
        ArrayOps.rotateRight(rotRight, 2);
        System.out.println("    After  Rotate Right by 2: " + ArrayOps.format(rotRight));
    }

    private boolean handleCreate(Scanner scanner) {
        MenuPrinter.printSubHeader("Create Array");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "createArray");
            return true;
        }
        if (mode == 1) {
            int[] arr1 = ArrayOps.createArray(3, 6, 9, 12);
            int[] arr2 = ArrayOps.createArray(5, -1);
            System.out.println("  From elements: " + ArrayOps.format(arr1));
            System.out.println("  Size 5, default -1: " + ArrayOps.format(arr2));
            return true;
        }
        System.out.println("  [1] From space-separated elements");
        System.out.println("  [2] From size and default value");
        int sub = InputHelper.readIntInRange(scanner, "Choose creation type (1-2): ", 1, 2);
        if (sub == 1) {
            int[] values = InputHelper.readIntArray(scanner, "Enter integers: ");
            System.out.println("  Created: " + ArrayOps.format(ArrayOps.createArray(values)));
        } else {
            int size = InputHelper.readIntInRange(scanner, "Enter size (>= 0): ", 0, 10000);
            int defVal = InputHelper.readInt(scanner, "Enter default value: ");
            System.out.println("  Created: " + ArrayOps.format(ArrayOps.createArray(size, defVal)));
        }
        return true;
    }

    private boolean handleIterate(Scanner scanner) {
        MenuPrinter.printSubHeader("Iterate Array");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "iterate");
            return true;
        }
        int[] arr = mode == 1
                ? ArrayOps.createArray(10, 20, 30, 40)
                : InputHelper.readIntArray(scanner, "Enter array: ");
        ArrayOps.iterate(arr);
        return true;
    }

    private boolean handleGet(Scanner scanner) {
        MenuPrinter.printSubHeader("Get Element");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "get");
            return true;
        }
        int[] arr = mode == 1 ? new int[]{15, 25, 35, 45} : InputHelper.readIntArray(scanner, "Enter array: ");
        int index = mode == 1 ? 2 : InputHelper.readInt(scanner, "Enter index: ");
        System.out.println("  Array: " + ArrayOps.format(arr));
        System.out.println("  Element at index " + index + " = " + ArrayOps.get(arr, index));
        return true;
    }

    private boolean handleSearch(Scanner scanner) {
        MenuPrinter.printSubHeader("Linear Search");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "linearSearch");
            return true;
        }
        int[] arr = mode == 1 ? new int[]{12, 45, 7, 89, 23} : InputHelper.readIntArray(scanner, "Enter array: ");
        int target = mode == 1 ? 89 : InputHelper.readInt(scanner, "Enter target value: ");
        int idx = ArrayOps.linearSearch(arr, target);
        System.out.println("  Array: " + ArrayOps.format(arr));
        System.out.println(idx >= 0 ? "  Found " + target + " at index " + idx : "  " + target + " not found (-1).");
        return true;
    }

    private boolean handleInsert(Scanner scanner) {
        MenuPrinter.printSubHeader("Insert Element(s)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "insertAt");
            CodeViewer.viewMethod(OPS_SOURCE, "insertMultipleAt");
            return true;
        }
        if (mode == 1) {
            int[] arr = {10, 20, 40, 50};
            System.out.println("  Original: " + ArrayOps.format(arr));
            System.out.println("  insertAt(2, 30): " + ArrayOps.format(ArrayOps.insertAt(arr, 2, 30)));
            System.out.println("  insertMultipleAt(2, [25, 30, 35]): "
                    + ArrayOps.format(ArrayOps.insertMultipleAt(arr, 2, new int[]{25, 30, 35})));
            return true;
        }
        int[] arr = InputHelper.readIntArray(scanner, "Enter base array: ");
        System.out.println("  [1] Insert single element");
        System.out.println("  [2] Insert multiple elements");
        int sub = InputHelper.readIntInRange(scanner, "Choose option (1-2): ", 1, 2);
        int index = InputHelper.readInt(scanner, "Enter insertion index (0.." + arr.length + "): ");
        if (sub == 1) {
            int val = InputHelper.readInt(scanner, "Enter value to insert: ");
            System.out.println("  Result: " + ArrayOps.format(ArrayOps.insertAt(arr, index, val)));
        } else {
            int[] vals = InputHelper.readIntArray(scanner, "Enter values to insert: ");
            System.out.println("  Result: " + ArrayOps.format(ArrayOps.insertMultipleAt(arr, index, vals)));
        }
        return true;
    }

    private boolean handleDelete(Scanner scanner) {
        MenuPrinter.printSubHeader("Delete Element(s)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "deleteAt");
            CodeViewer.viewMethod(OPS_SOURCE, "deleteByValue");
            return true;
        }
        if (mode == 1) {
            int[] arr = {10, 20, 30, 20, 40};
            System.out.println("  Original: " + ArrayOps.format(arr));
            System.out.println("  deleteAt(2): " + ArrayOps.format(ArrayOps.deleteAt(arr, 2)));
            System.out.println("  deleteByValue(20) [all occurrences]: "
                    + ArrayOps.format(ArrayOps.deleteByValue(arr, 20)));
            return true;
        }
        int[] arr = InputHelper.readIntArray(scanner, "Enter array: ");
        System.out.println("  [1] Delete by index");
        System.out.println("  [2] Delete all occurrences by value");
        int sub = InputHelper.readIntInRange(scanner, "Choose option (1-2): ", 1, 2);
        if (sub == 1) {
            int index = InputHelper.readInt(scanner, "Enter index to delete: ");
            System.out.println("  Result: " + ArrayOps.format(ArrayOps.deleteAt(arr, index)));
        } else {
            int value = InputHelper.readInt(scanner, "Enter value to delete: ");
            System.out.println("  Result: " + ArrayOps.format(ArrayOps.deleteByValue(arr, value)));
        }
        return true;
    }

    private boolean handleFilter(Scanner scanner) {
        MenuPrinter.printSubHeader("Filter Array");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "filter");
            return true;
        }
        int[] arr = mode == 1 ? new int[]{3, 8, 12, 5, 19, 24} : InputHelper.readIntArray(scanner, "Enter array: ");
        if (mode == 1) {
            System.out.println("  Original: " + ArrayOps.format(arr));
            System.out.println("  Even numbers: " + ArrayOps.format(ArrayOps.filter(arr, n -> n % 2 == 0)));
            System.out.println("  Greater than 10: " + ArrayOps.format(ArrayOps.filter(arr, n -> n > 10)));
            return true;
        }
        System.out.println("  [1] Even numbers");
        System.out.println("  [2] Odd numbers");
        System.out.println("  [3] Greater than threshold");
        int sub = InputHelper.readIntInRange(scanner, "Choose filter (1-3): ", 1, 3);
        IntPredicate pred;
        if (sub == 1) {
            pred = n -> n % 2 == 0;
        } else if (sub == 2) {
            pred = n -> n % 2 != 0;
        } else {
            int threshold = InputHelper.readInt(scanner, "Enter threshold: ");
            pred = n -> n > threshold;
        }
        System.out.println("  Filtered: " + ArrayOps.format(ArrayOps.filter(arr, pred)));
        return true;
    }

    private boolean handleSubArray(Scanner scanner) {
        MenuPrinter.printSubHeader("Fetch Sub-Array [start, end)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "subArray");
            return true;
        }
        int[] arr = mode == 1 ? new int[]{10, 20, 30, 40, 50, 60} : InputHelper.readIntArray(scanner, "Enter array: ");
        int start = mode == 1 ? 1 : InputHelper.readInt(scanner, "Enter startIndex (inclusive): ");
        int end = mode == 1 ? 4 : InputHelper.readInt(scanner, "Enter endIndex (exclusive): ");
        System.out.println("  Original: " + ArrayOps.format(arr));
        System.out.println("  Sub-Array [" + start + ", " + end + "): "
                + ArrayOps.format(ArrayOps.subArray(arr, start, end)));
        return true;
    }

    private boolean handleMerge(Scanner scanner) {
        MenuPrinter.printSubHeader("Merge Arrays");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "merge");
            CodeViewer.viewMethod(OPS_SOURCE, "mergeSorted");
            return true;
        }
        int[] arr1 = mode == 1 ? new int[]{1, 4, 7} : InputHelper.readIntArray(scanner, "Enter first array: ");
        int[] arr2 = mode == 1 ? new int[]{2, 5, 8} : InputHelper.readIntArray(scanner, "Enter second array: ");
        if (mode == 1) {
            System.out.println("  Array 1: " + ArrayOps.format(arr1));
            System.out.println("  Array 2: " + ArrayOps.format(arr2));
            System.out.println("  Concatenated: " + ArrayOps.format(ArrayOps.merge(arr1, arr2)));
            System.out.println("  Sorted Merge: " + ArrayOps.format(ArrayOps.mergeSorted(arr1, arr2)));
            return true;
        }
        System.out.println("  [1] Concatenate");
        System.out.println("  [2] Two-pointer sorted merge (assumes both arrays are sorted)");
        int sub = InputHelper.readIntInRange(scanner, "Choose merge type (1-2): ", 1, 2);
        int[] merged = sub == 1 ? ArrayOps.merge(arr1, arr2) : ArrayOps.mergeSorted(arr1, arr2);
        System.out.println("  Merged: " + ArrayOps.format(merged));
        return true;
    }

    private boolean handleReverse(Scanner scanner) {
        MenuPrinter.printSubHeader("Reverse Array (In-Place)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "reverse");
            return true;
        }
        int[] arr = mode == 1
                ? ArrayOps.createArray(1, 2, 3, 4, 5)
                : InputHelper.readIntArray(scanner, "Enter array: ");
        System.out.println("  Before: " + ArrayOps.format(arr));
        ArrayOps.reverse(arr);
        System.out.println("  After : " + ArrayOps.format(arr));
        return true;
    }

    private boolean handleRotate(Scanner scanner) {
        MenuPrinter.printSubHeader("Rotate Array (3-Step Reversal)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(OPS_SOURCE, "rotateLeft");
            CodeViewer.viewMethod(OPS_SOURCE, "rotateRight");
            return true;
        }
        int[] arr = mode == 1 ? new int[]{1, 2, 3, 4, 5, 6} : InputHelper.readIntArray(scanner, "Enter array: ");
        if (mode == 1) {
            int[] leftCopy = ArrayOps.createArray(arr);
            int[] rightCopy = ArrayOps.createArray(arr);
            ArrayOps.rotateLeft(leftCopy, 2);
            ArrayOps.rotateRight(rightCopy, 2);
            System.out.println("  Original       : " + ArrayOps.format(arr));
            System.out.println("  Rotate Left  2 : " + ArrayOps.format(leftCopy));
            System.out.println("  Rotate Right 2 : " + ArrayOps.format(rightCopy));
            return true;
        }
        System.out.println("  [1] Rotate Left");
        System.out.println("  [2] Rotate Right");
        int dir = InputHelper.readIntInRange(scanner, "Choose direction (1-2): ", 1, 2);
        int k = InputHelper.readInt(scanner, "Enter rotation count k (supports k >= n and negative k): ");
        System.out.println("  Before: " + ArrayOps.format(arr));
        if (dir == 1) {
            ArrayOps.rotateLeft(arr, k);
        } else {
            ArrayOps.rotateRight(arr, k);
        }
        System.out.println("  After : " + ArrayOps.format(arr));
        return true;
    }
}

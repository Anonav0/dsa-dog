package com.dsa.heaps;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Binary Heap implementation supporting both Min-Heap and Max-Heap modes
 * built from scratch without {@code java.util.PriorityQueue} or {@code Arrays.copyOf}.
 * Includes an interactive {@link #runMenu(Scanner, boolean)} wired to {@link CodeViewer}.
 */
public class BinaryHeap {

    private static final String SOURCE_PATH = "src/com/dsa/heaps/BinaryHeap.java";

    private int[] heap;
    private int size;
    private int capacity;
    private final boolean isMinHeap;

    /**
     * Constructs an empty {@code BinaryHeap} with the given initial {@code capacity} and mode.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(capacity)
     *
     * @param capacity  initial array capacity (must be {@code > 0})
     * @param isMinHeap {@code true} for Min-Heap, {@code false} for Max-Heap
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public BinaryHeap(int capacity, boolean isMinHeap) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Heap capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.heap = new int[capacity];
        this.size = 0;
        this.isMinHeap = isMinHeap;
    }

    /**
     * Builds a {@code BinaryHeap} from {@code arr} in {@code O(n)} linear time
     * using Floyd's bottom-up heap construction.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr       source array (if null or empty, returns an empty heap)
     * @param isMinHeap {@code true} for Min-Heap, {@code false} for Max-Heap
     * @return constructed {@code BinaryHeap}
     */
    public static BinaryHeap buildHeap(int[] arr, boolean isMinHeap) {
        if (arr == null || arr.length == 0) {
            return new BinaryHeap(8, isMinHeap);
        }
        BinaryHeap bh = new BinaryHeap(arr.length, isMinHeap);
        for (int i = 0; i < arr.length; i++) {
            bh.heap[i] = arr[i];
        }
        bh.size = arr.length;
        for (int i = (bh.size / 2) - 1; i >= 0; i--) {
            bh.heapify(i);
        }
        return bh;
    }

    /**
     * Restores the heap invariant downward (sift-down) starting at {@code index}.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param index starting node index
     */
    public void heapify(int index) {
        int curr = index;
        while (true) {
            int left = 2 * curr + 1;
            int right = 2 * curr + 2;
            int best = curr;

            if (left < size && hasHigherPriority(heap[left], heap[best])) {
                best = left;
            }
            if (right < size && hasHigherPriority(heap[right], heap[best])) {
                best = right;
            }
            if (best == curr) {
                break;
            }
            swap(curr, best);
            curr = best;
        }
    }

    /**
     * Restores the heap invariant upward (sift-up) starting at {@code index}.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param index starting node index
     */
    public void siftUp(int index) {
        int curr = index;
        while (curr > 0) {
            int parent = (curr - 1) / 2;
            if (hasHigherPriority(heap[curr], heap[parent])) {
                swap(curr, parent);
                curr = parent;
            } else {
                break;
            }
        }
    }

    /**
     * Inserts {@code value} into the heap, doubling capacity if needed, and sifts up.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(1) amortized
     *
     * @param value element to insert
     */
    public void insert(int value) {
        if (size == capacity) {
            resize();
        }
        heap[size] = value;
        size++;
        siftUp(size - 1);
    }

    /**
     * Deletes the first occurrence of {@code value} from the heap and restores the
     * heap invariant via {@link #siftUp(int)} or {@link #heapify(int)}.
     *
     * <p>Time Complexity: O(n) search + O(log n) heapify, Space Complexity: O(1)
     *
     * @param value element to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int value) {
        int idx = -1;
        for (int i = 0; i < size; i++) {
            if (heap[i] == value) {
                idx = i;
                break;
            }
        }
        if (idx == -1) {
            return false;
        }

        size--;
        if (idx == size) {
            return true;
        }

        heap[idx] = heap[size];
        if (idx > 0 && hasHigherPriority(heap[idx], heap[(idx - 1) / 2])) {
            siftUp(idx);
        } else {
            heapify(idx);
        }
        return true;
    }

    /**
     * Returns the root element (minimum in Min-Heap, maximum in Max-Heap) without removing it.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return root element
     * @throws IllegalStateException if the heap is empty
     */
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty.");
        }
        return heap[0];
    }

    /**
     * Removes and returns the root element (minimum or maximum) and restores the heap invariant.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @return extracted root element
     * @throws IllegalStateException if the heap is empty
     */
    public int extract() {
        if (isEmpty()) {
            throw new IllegalStateException("Heap is empty.");
        }
        int root = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heapify(0);
        }
        return root;
    }

    /**
     * Checks whether the heap contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of elements currently in the heap.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return element count
     */
    public int size() {
        return size;
    }

    /**
     * Returns {@code true} if configured as Min-Heap, {@code false} for Max-Heap.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return heap mode
     */
    public boolean isMinHeap() {
        return isMinHeap;
    }

    /**
     * Prints both the raw backing array and a level-order tree view grouped by level.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Heap is empty: []");
            return;
        }
        StringBuilder arrStr = new StringBuilder("  Array: [");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                arrStr.append(", ");
            }
            arrStr.append(heap[i]);
        }
        arrStr.append("]");
        System.out.println(arrStr);

        System.out.println("  Levels:");
        int level = 0;
        int idx = 0;
        int levelCount = 1;
        while (idx < size) {
            StringBuilder lvl = new StringBuilder("    L").append(level++).append(": ");
            int end = Math.min(size, idx + levelCount);
            for (int i = idx; i < end; i++) {
                lvl.append(heap[i]).append(" ");
            }
            System.out.println(lvl);
            idx = end;
            levelCount *= 2;
        }
    }

    private boolean hasHigherPriority(int a, int b) {
        return isMinHeap ? (a < b) : (a > b);
    }

    private void swap(int i, int j) {
        int tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    private void resize() {
        int newCapacity = capacity * 2;
        int[] grown = new int[newCapacity];
        for (int i = 0; i < size; i++) {
            grown[i] = heap[i];
        }
        heap = grown;
        capacity = newCapacity;
    }

    /**
     * Convenience overload defaulting to Min-Heap interactive menu.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        runMenu(scanner, true);
    }

    /**
     * Interactive CLI sub-menu for {@link BinaryHeap} wired to {@link CodeViewer}.
     *
     * @param scanner   shared console scanner
     * @param isMinHeap {@code true} for Min-Heap, {@code false} for Max-Heap
     */
    public static void runMenu(Scanner scanner, boolean isMinHeap) {
        String label = isMinHeap ? "MIN-HEAP" : "MAX-HEAP";
        BinaryHeap bh = buildHeap(new int[]{40, 15, 30, 10, 50, 20}, isMinHeap);

        while (true) {
            MenuPrinter.printHeader("BINARY " + label + " (com.dsa.heaps)");
            bh.display();
            System.out.println("  Size: " + bh.size() + " | Empty: " + bh.isEmpty());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Build Heap / Heapify from Array");
            System.out.println("   3. Insert Element");
            System.out.println("   4. Delete Element");
            System.out.println("   5. Peek (" + (isMinHeap ? "Min" : "Max") + ")");
            System.out.println("   6. Extract (" + (isMinHeap ? "Min" : "Max") + ")");
            System.out.println("   7. View Full BinaryHeap.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 7);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo(isMinHeap);
                    case 2 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "buildHeap");
                            CodeViewer.viewMethod(SOURCE_PATH, "heapify");
                        } else if (mode == 1) {
                            BinaryHeap demo = buildHeap(new int[]{45, 20, 14, 12, 31, 7, 11, 13, 7}, isMinHeap);
                            demo.display();
                        } else {
                            int[] arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                            bh = buildHeap(arr, isMinHeap);
                            bh.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "insert");
                            CodeViewer.viewMethod(SOURCE_PATH, "siftUp");
                        } else if (mode == 1) {
                            BinaryHeap demo = buildHeap(new int[]{20, 30, 40}, isMinHeap);
                            int extreme = isMinHeap ? 5 : 99;
                            System.out.println("  Inserting " + extreme + ":");
                            demo.insert(extreme);
                            demo.display();
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter value to insert: ");
                            bh.insert(val);
                            bh.display();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                        } else if (mode == 1) {
                            BinaryHeap demo = buildHeap(new int[]{10, 20, 30, 40, 50}, isMinHeap);
                            demo.display();
                            System.out.println("  delete(20) -> " + demo.delete(20));
                            demo.display();
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter value to delete: ");
                            System.out.println(bh.delete(val) ? "  Deleted " + val + "." : "  " + val + " not found.");
                            bh.display();
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "peek");
                        } else {
                            System.out.println("  peek() = " + bh.peek());
                        }
                    }
                    case 6 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "extract");
                        } else if (mode == 1) {
                            BinaryHeap demo = buildHeap(new int[]{40, 15, 30, 10, 50}, isMinHeap);
                            System.out.println("  extract() -> " + demo.extract());
                            demo.display();
                        } else {
                            System.out.println("  extract() -> " + bh.extract());
                            bh.display();
                        }
                    }
                    case 7 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalStateException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo(boolean isMinHeap) {
        String label = isMinHeap ? "Min-Heap" : "Max-Heap";
        MenuPrinter.printSubHeader("Full Quick Demo: Binary " + label);
        int[] sample = {40, 15, 30, 10, 50, 20, 15};
        BinaryHeap demo = buildHeap(sample, isMinHeap);
        System.out.println("1. Built from [40, 15, 30, 10, 50, 20, 15]:");
        demo.display();

        int extreme = isMinHeap ? 5 : 99;
        System.out.println("\n2. Insert extreme value " + extreme + ":");
        demo.insert(extreme);
        demo.display();
        System.out.println("   peek() = " + demo.peek());

        System.out.println("\n3. Delete interior element 20 -> " + demo.delete(20) + ":");
        demo.display();

        System.out.println("\n4. Extracting all elements in priority order:");
        System.out.print("   ");
        while (!demo.isEmpty()) {
            System.out.print(demo.extract() + " ");
        }
        System.out.println();
    }
}

package com.dsa.queues;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Binary heap-backed Priority Queue implementation built from scratch without
 * {@code java.util.PriorityQueue}. Supports both Min-Heap (lower priority number = higher urgency)
 * and Max-Heap modes, plus {@link #updatePriority(String, int)} and an interactive
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class CustomPriorityQueue {

    private static final String SOURCE_PATH = "src/com/dsa/queues/CustomPriorityQueue.java";

    /**
     * Heap entry pairing a string item label with its integer priority.
     */
    public static class Entry {
        final String item;
        int priority;

        Entry(String item, int priority) {
            this.item = item;
            this.priority = priority;
        }

        @Override
        public String toString() {
            return "(\"" + item + "\", p=" + priority + ")";
        }
    }

    private final Entry[] heap;
    private final int capacity;
    private final boolean isMinHeap;
    private int size;

    /**
     * Constructs a Min-Heap {@code CustomPriorityQueue} (lower number = higher urgency).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(n) where {@code n = capacity}
     *
     * @param capacity maximum number of entries (must be {@code > 0})
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public CustomPriorityQueue(int capacity) {
        this(capacity, true);
    }

    /**
     * Constructs a configurable Min-Heap or Max-Heap {@code CustomPriorityQueue}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(n) where {@code n = capacity}
     *
     * @param capacity  maximum number of entries (must be {@code > 0})
     * @param isMinHeap {@code true} for Min-Heap, {@code false} for Max-Heap
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public CustomPriorityQueue(int capacity, boolean isMinHeap) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Priority Queue capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.isMinHeap = isMinHeap;
        this.heap = new Entry[capacity];
        this.size = 0;
    }

    /**
     * Inserts a new {@code (item, priority)} entry into the heap and restores heap order.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param item     task or element label
     * @param priority priority value
     * @throws IllegalStateException    if the priority queue is full
     * @throws IllegalArgumentException if {@code item} is null or blank
     */
    public void enqueue(String item, int priority) {
        if (isFull()) {
            throw new IllegalStateException("Priority Queue Overflow: capacity (" + capacity + ") reached.");
        }
        if (item == null || item.isBlank()) {
            throw new IllegalArgumentException("Item label cannot be blank.");
        }
        heap[size] = new Entry(item.trim(), priority);
        size++;
        siftUp(size - 1);
    }

    /**
     * Removes and returns the highest-priority entry at the root of the heap.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @return extracted root {@link Entry}
     * @throws IllegalStateException if the priority queue is empty
     */
    public Entry dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority Queue Underflow: queue is empty.");
        }
        Entry root = heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        if (size > 0) {
            siftDown(0);
        }
        return root;
    }

    /**
     * Returns the highest-priority entry without removing it.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return root {@link Entry}
     * @throws IllegalStateException if the priority queue is empty
     */
    public Entry peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Priority Queue is empty.");
        }
        return heap[0];
    }

    /**
     * Searches for {@code item} (case-insensitive) and updates its priority to {@code newPriority},
     * restoring heap order via {@code siftUp} or {@code siftDown}.
     *
     * <p>Time Complexity: O(n) search + O(log n) heapify, Space Complexity: O(1)
     *
     * @param item        label of the entry to update
     * @param newPriority new priority value
     * @return {@code true} if the item was found and updated, {@code false} otherwise
     */
    public boolean updatePriority(String item, int newPriority) {
        if (item == null || item.isBlank()) {
            return false;
        }
        String target = item.trim();
        int idx = -1;
        for (int i = 0; i < size; i++) {
            if (heap[i].item.equalsIgnoreCase(target)) {
                idx = i;
                break;
            }
        }
        if (idx == -1) {
            return false;
        }

        int oldPriority = heap[idx].priority;
        heap[idx].priority = newPriority;
        boolean higherUrgency = isMinHeap ? (newPriority < oldPriority) : (newPriority > oldPriority);
        if (higherUrgency) {
            siftUp(idx);
        } else if (newPriority != oldPriority) {
            siftDown(idx);
        }
        return true;
    }

    /**
     * Checks whether the priority queue contains zero entries.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Checks whether the priority queue has reached its maximum capacity.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if full
     */
    public boolean isFull() {
        return size == capacity;
    }

    /**
     * Returns the current number of entries in the priority queue.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return entry count
     */
    public int size() {
        return size;
    }

    /**
     * Prints all heap entries in array-backed heap order.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Priority Queue is empty: []");
            return;
        }
        StringBuilder sb = new StringBuilder("  Heap [");
        for (int i = 0; i < size; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(i).append(": ").append(heap[i]);
        }
        sb.append("]");
        System.out.println(sb);
    }

    private void siftUp(int index) {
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

    private void siftDown(int index) {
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

    private boolean hasHigherPriority(Entry a, Entry b) {
        return isMinHeap ? (a.priority < b.priority) : (a.priority > b.priority);
    }

    private void swap(int i, int j) {
        Entry temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }

    /**
     * Interactive CLI sub-menu for {@link CustomPriorityQueue} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        CustomPriorityQueue pq = new CustomPriorityQueue(6, true);

        while (true) {
            MenuPrinter.printHeader("PRIORITY QUEUE — HEAP-BACKED (com.dsa.queues)");
            pq.display();
            System.out.println("  Mode: " + (pq.isMinHeap ? "Min-Heap" : "Max-Heap")
                    + " | Size: " + pq.size() + " | Empty: " + pq.isEmpty() + " | Full: " + pq.isFull());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Enqueue (Item + Priority)");
            System.out.println("   3. Dequeue Highest Priority");
            System.out.println("   4. Peek");
            System.out.println("   5. Update Priority");
            System.out.println("   6. IsEmpty");
            System.out.println("   7. IsFull");
            System.out.println("   8. Size");
            System.out.println("   9. Create New Priority Queue (Capacity & Min/Max)");
            System.out.println("  10. View Full CustomPriorityQueue.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 10);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo();
                    case 2 -> shouldPause = handleEnqueue(scanner, pq);
                    case 3 -> shouldPause = handleDequeue(scanner, pq);
                    case 4 -> shouldPause = handlePeek(scanner, pq);
                    case 5 -> shouldPause = handleUpdatePriority(scanner, pq);
                    case 6 -> shouldPause = handleCheck(scanner, "IsEmpty", pq.isEmpty(), "isEmpty");
                    case 7 -> shouldPause = handleCheck(scanner, "IsFull", pq.isFull(), "isFull");
                    case 8 -> shouldPause = handleCheck(scanner, "Size", pq.size(), "size");
                    case 9 -> {
                        int cap = InputHelper.readInt(scanner, "Enter positive capacity: ");
                        System.out.println("  [1] Min-Heap (lower number = higher urgency)");
                        System.out.println("  [2] Max-Heap (higher number = higher urgency)");
                        int heapType = InputHelper.readIntInRange(scanner, "Choose heap type (1-2): ", 1, 2);
                        pq = new CustomPriorityQueue(cap, heapType == 1);
                        System.out.println("  Created " + (heapType == 1 ? "Min-Heap" : "Max-Heap")
                                + " PriorityQueue with capacity " + cap + ".");
                    }
                    case 10 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private static boolean handleEnqueue(Scanner scanner, CustomPriorityQueue pq) {
        MenuPrinter.printSubHeader("Enqueue");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "enqueue");
            return true;
        }
        if (mode == 1) {
            CustomPriorityQueue demo = new CustomPriorityQueue(4);
            demo.enqueue("Normal", 5);
            demo.enqueue("Emergency", 1);
            demo.enqueue("Urgent", 2);
            demo.display();
            return true;
        }
        String item = InputHelper.readString(scanner, "Enter item label: ");
        int priority = InputHelper.readInt(scanner, "Enter priority (integer): ");
        pq.enqueue(item, priority);
        pq.display();
        return true;
    }

    private static boolean handleDequeue(Scanner scanner, CustomPriorityQueue pq) {
        MenuPrinter.printSubHeader("Dequeue");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "dequeue");
            return true;
        }
        if (mode == 1) {
            CustomPriorityQueue demo = new CustomPriorityQueue(4);
            demo.enqueue("Low", 5);
            demo.enqueue("High", 1);
            demo.display();
            System.out.println("  dequeue() -> " + demo.dequeue());
            demo.display();
            return true;
        }
        System.out.println("  dequeue() -> " + pq.dequeue());
        pq.display();
        return true;
    }

    private static boolean handlePeek(Scanner scanner, CustomPriorityQueue pq) {
        MenuPrinter.printSubHeader("Peek");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "peek");
            return true;
        }
        if (mode == 1) {
            CustomPriorityQueue demo = new CustomPriorityQueue(3);
            demo.enqueue("Task A", 4);
            demo.enqueue("Task B", 1);
            demo.display();
            System.out.println("  peek() -> " + demo.peek());
            return true;
        }
        System.out.println("  peek() -> " + pq.peek());
        return true;
    }

    private static boolean handleUpdatePriority(Scanner scanner, CustomPriorityQueue pq) {
        MenuPrinter.printSubHeader("Update Priority");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "updatePriority");
            return true;
        }
        if (mode == 1) {
            CustomPriorityQueue demo = new CustomPriorityQueue(4);
            demo.enqueue("Backup", 8);
            demo.enqueue("AuthFix", 3);
            demo.enqueue("Logging", 5);
            System.out.println("  Before:");
            demo.display();
            System.out.println("  Promoting 'Backup' to priority 1 -> updated=" + demo.updatePriority("Backup", 1));
            demo.display();
            System.out.println("  Demoting 'Backup' to priority 9 -> updated=" + demo.updatePriority("Backup", 9));
            demo.display();
            return true;
        }
        String item = InputHelper.readString(scanner, "Enter item label to update: ");
        int newPriority = InputHelper.readInt(scanner, "Enter new priority: ");
        boolean updated = pq.updatePriority(item, newPriority);
        System.out.println(updated ? "  Updated '" + item + "' to priority " + newPriority + "." : "  Item '" + item + "' not found.");
        pq.display();
        return true;
    }

    private static boolean handleCheck(Scanner scanner, String label, Object currentValue, String methodName) {
        MenuPrinter.printSubHeader(label);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, methodName);
            return true;
        }
        System.out.println("  " + methodName + "() = " + currentValue);
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: CustomPriorityQueue (Min-Heap, capacity = 4)");
        CustomPriorityQueue demo = new CustomPriorityQueue(4);

        System.out.println("1. Enqueueing tasks with mixed priorities:");
        demo.enqueue("RoutineCheck", 5);
        demo.enqueue("CriticalAlert", 1);
        demo.enqueue("UrgentPatch", 2);
        demo.enqueue("BackgroundSync", 8);
        demo.display();
        System.out.println("   peek() -> " + demo.peek() + " | isFull=" + demo.isFull());

        System.out.println("\n2. Updating 'BackgroundSync' priority from 8 -> 0 (promoting to front):");
        demo.updatePriority("BackgroundSync", 0);
        demo.display();
        System.out.println("   peek() -> " + demo.peek());

        System.out.println("\n3. Attempting updatePriority on missing item:");
        System.out.println("   updatePriority('Missing', 1) -> " + demo.updatePriority("Missing", 1));

        System.out.println("\n4. Dequeueing all tasks in priority order:");
        while (!demo.isEmpty()) {
            System.out.println("   dequeue() -> " + demo.dequeue());
        }
        demo.display();
    }
}

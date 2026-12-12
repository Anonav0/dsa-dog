package com.dsa.linkedlists;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Pure-Java Circular Linked List implementation built from scratch without
 * {@code java.util.LinkedList}. Maintains {@code head}, {@code tail}, and {@code size}
 * with {@code tail.next == head} whenever non-empty. Includes an interactive
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class CircularLinkedList {

    private static final String SOURCE_PATH = "src/com/dsa/linkedlists/CircularLinkedList.java";

    /**
     * Node of a circular singly linked list storing an integer payload and next pointer.
     */
    public static class Node {
        int data;
        Node next;

        Node(int data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * Constructs an empty circular linked list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public CircularLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Creates a new {@code CircularLinkedList} populated with elements from {@code arr}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr source array (if null or empty, returns an empty list)
     * @return newly constructed circular linked list
     */
    public static CircularLinkedList createFromArray(int[] arr) {
        CircularLinkedList list = new CircularLinkedList();
        if (arr == null || arr.length == 0) {
            return list;
        }
        for (int value : arr) {
            list.insertAtEnd(value);
        }
        return list;
    }

    /**
     * Displays the circular list using a {@code do-while} loop, printing
     * {@code 10 -> 20 -> 30 -> (back to head: 10)}. Safely guards against broken cycles.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (head == null) {
            System.out.println("  List: (empty) -> null");
            return;
        }
        StringBuilder sb = new StringBuilder("  List: ");
        Node curr = head;
        int visited = 0;
        do {
            sb.append(curr.data).append(" -> ");
            curr = curr.next;
            visited++;
        } while (curr != null && curr != head && visited < size);

        if (curr == head) {
            sb.append("(back to head: ").append(head.data).append(")");
        } else {
            sb.append("null [CYCLE BROKEN]");
        }
        System.out.println(sb);
    }

    /**
     * Iterates through the circular list once using a {@code do-while} loop and prints
     * each index-value pair.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void iterate() {
        if (head == null) {
            System.out.println("  (empty list)");
            return;
        }
        Node curr = head;
        int index = 0;
        do {
            System.out.println("  [" + index + "] = " + curr.data);
            curr = curr.next;
            index++;
        } while (curr != null && curr != head && index < size);
    }

    /**
     * Returns the element at 0-based {@code index}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param index 0-based position ({@code 0 <= index < size})
     * @return value at {@code index}
     * @throws IndexOutOfBoundsException if {@code index} is out of range
     */
    public int get(int index) {
        checkElementIndex(index);
        Node curr = head;
        for (int i = 0; i < index; i++) {
            curr = curr.next;
        }
        return curr.data;
    }

    /**
     * Searches for the first occurrence of {@code value} in one full loop and returns
     * its 0-based index, or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param value target integer
     * @return 0-based index, or {@code -1} if absent
     */
    public int find(int value) {
        if (head == null) {
            return -1;
        }
        Node curr = head;
        int index = 0;
        do {
            if (curr.data == value) {
                return index;
            }
            curr = curr.next;
            index++;
        } while (curr != null && curr != head && index < size);
        return -1;
    }

    /**
     * Inserts {@code value} at the start of the circular list in {@code O(1)} time
     * by updating {@code head} and {@code tail.next}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to insert
     */
    public void insertAtStart(int value) {
        Node newNode = new Node(value);
        if (head == null) {
            head = newNode;
            tail = newNode;
            tail.next = head;
        } else {
            newNode.next = head;
            head = newNode;
            tail.next = head;
        }
        size++;
    }

    /**
     * Inserts {@code value} at the end of the circular list in {@code O(1)} time
     * using {@code tail}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to insert
     */
    public void insertAtEnd(int value) {
        Node newNode = new Node(value);
        if (head == null) {
            head = newNode;
            tail = newNode;
            tail.next = head;
        } else {
            newNode.next = head;
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Inserts {@code value} at 0-based {@code index} ({@code 0 <= index <= size})
     * while preserving {@code tail.next == head}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param index insertion position
     * @param value element to insert
     * @throws IndexOutOfBoundsException if {@code index < 0 || index > size}
     */
    public void insertAt(int index, int value) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException(
                    "Insertion index " + index + " out of bounds for size " + size + ".");
        }
        if (index == 0) {
            insertAtStart(value);
            return;
        }
        if (index == size) {
            insertAtEnd(value);
            return;
        }
        Node prev = head;
        for (int i = 0; i < index - 1; i++) {
            prev = prev.next;
        }
        Node newNode = new Node(value);
        newNode.next = prev.next;
        prev.next = newNode;
        size++;
    }

    /**
     * Removes and returns the first element of the circular list in {@code O(1)} time.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return removed value
     * @throws NoSuchElementException if the list is empty
     */
    public int deleteFromStart() {
        requireNonEmpty();
        int removed = head.data;
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            head = head.next;
            tail.next = head;
        }
        size--;
        return removed;
    }

    /**
     * Removes and returns the last element of the circular list, updating {@code tail}
     * and {@code tail.next = head}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @return removed value
     * @throws NoSuchElementException if the list is empty
     */
    public int deleteFromEnd() {
        requireNonEmpty();
        int removed = tail.data;
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            Node curr = head;
            while (curr.next != tail) {
                curr = curr.next;
            }
            curr.next = head;
            tail = curr;
        }
        size--;
        return removed;
    }

    /**
     * Removes and returns the element at {@code index}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param index 0-based index ({@code 0 <= index < size})
     * @return removed value
     * @throws NoSuchElementException    if the list is empty
     * @throws IndexOutOfBoundsException if {@code index} is out of bounds
     */
    public int deleteAt(int index) {
        requireNonEmpty();
        checkElementIndex(index);
        if (index == 0) {
            return deleteFromStart();
        }
        if (index == size - 1) {
            return deleteFromEnd();
        }
        Node prev = head;
        for (int i = 0; i < index - 1; i++) {
            prev = prev.next;
        }
        int removed = prev.next.data;
        prev.next = prev.next.next;
        size--;
        return removed;
    }

    /**
     * Removes the first occurrence of {@code value} if present.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param value element to remove
     * @return {@code true} if removed, {@code false} otherwise
     * @throws NoSuchElementException if the list is empty
     */
    public boolean deleteByValue(int value) {
        requireNonEmpty();
        if (head.data == value) {
            deleteFromStart();
            return true;
        }
        Node prev = head;
        for (int i = 0; i < size - 1; i++) {
            if (prev.next.data == value) {
                if (prev.next == tail) {
                    tail = prev;
                }
                prev.next = prev.next.next;
                size--;
                return true;
            }
            prev = prev.next;
        }
        return false;
    }

    /**
     * Checks whether the list contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Returns the number of elements in the list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return current element count
     */
    public int size() {
        return size;
    }

    /**
     * Returns a new {@code CircularLinkedList} formed by concatenating {@code this}
     * followed by {@code other} with valid circular linking ({@code tail.next == head})
     * and without mutating either original list.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param other second list to append
     * @return new concatenated circular list
     * @throws IllegalArgumentException if {@code other} is null
     */
    public CircularLinkedList concat(CircularLinkedList other) {
        if (other == null) {
            throw new IllegalArgumentException("Other list cannot be null.");
        }
        CircularLinkedList result = new CircularLinkedList();
        if (this.head != null) {
            Node curr = this.head;
            int count = 0;
            do {
                result.insertAtEnd(curr.data);
                curr = curr.next;
                count++;
            } while (curr != null && curr != this.head && count < this.size);
        }
        if (other.head != null) {
            Node curr = other.head;
            int count = 0;
            do {
                result.insertAtEnd(curr.data);
                curr = curr.next;
                count++;
            } while (curr != null && curr != other.head && count < other.size);
        }
        return result;
    }

    /**
     * Merges two sorted (non-decreasing) circular linked lists into a new sorted
     * {@code CircularLinkedList} with valid circular linking.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param list1 first sorted list
     * @param list2 second sorted list
     * @return newly allocated merged sorted circular list
     * @throws IllegalArgumentException if either list is null
     */
    public static CircularLinkedList mergeSorted(CircularLinkedList list1, CircularLinkedList list2) {
        if (list1 == null || list2 == null) {
            throw new IllegalArgumentException("Input lists cannot be null.");
        }
        CircularLinkedList merged = new CircularLinkedList();
        Node p1 = list1.head;
        Node p2 = list2.head;
        int c1 = 0;
        int c2 = 0;

        while (p1 != null && c1 < list1.size && p2 != null && c2 < list2.size) {
            if (p1.data <= p2.data) {
                merged.insertAtEnd(p1.data);
                p1 = p1.next;
                c1++;
            } else {
                merged.insertAtEnd(p2.data);
                p2 = p2.next;
                c2++;
            }
        }
        while (p1 != null && c1 < list1.size) {
            merged.insertAtEnd(p1.data);
            p1 = p1.next;
            c1++;
        }
        while (p2 != null && c2 < list2.size) {
            merged.insertAtEnd(p2.data);
            p2 = p2.next;
            c2++;
        }
        return merged;
    }

    /**
     * Reverses the circular linked list in-place while preserving {@code tail.next == head}
     * and updating both {@code head} and {@code tail}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void reverse() {
        if (size <= 1) {
            return;
        }
        tail.next = null;
        Node prev = null;
        Node curr = head;
        while (curr != null) {
            Node next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        tail = head;
        head = prev;
        tail.next = head;
    }

    /**
     * Checks circular integrity using Floyd's Tortoise and Hare algorithm.
     * Returns {@code true} for any valid non-empty circular list, and {@code false} if empty or broken.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @return {@code true} if a cycle is detected
     */
    public boolean hasCycle() {
        Node slow = head;
        Node fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                return true;
            }
        }
        return false;
    }

    /**
     * Temporarily breaks the circular link ({@code tail.next = null}) for cycle-detection demos.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public void breakCycleForTest() {
        if (tail != null) {
            tail.next = null;
        }
    }

    /**
     * Restores the circular link ({@code tail.next = head}) after {@link #breakCycleForTest()}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public void restoreCycle() {
        if (tail != null) {
            tail.next = head;
        }
    }

    private void requireNonEmpty() {
        if (head == null) {
            throw new NoSuchElementException("CircularLinkedList is empty.");
        }
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for size " + size + ".");
        }
    }

    /**
     * Interactive CLI sub-menu for Circular Linked List operations with Quick Demo,
     * Custom Input, and live {@link CodeViewer} support.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        CircularLinkedList list = createFromArray(new int[]{10, 20, 30, 40});

        while (true) {
            MenuPrinter.printHeader("CIRCULAR LINKED LIST (com.dsa.linkedlists)");
            list.display();
            System.out.println("  Size: " + list.size() + " | Empty: " + list.isEmpty());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Create from Array");
            System.out.println("   3. Iterate / Display");
            System.out.println("   4. Get Element by Index");
            System.out.println("   5. Find Element by Value");
            System.out.println("   6. Insert (Start / End / Index)");
            System.out.println("   7. Delete (Start / End / Index / Value)");
            System.out.println("   8. Merge Lists (Concat / Merge Sorted)");
            System.out.println("   9. Reverse List");
            System.out.println("  10. Cycle Integrity Check (Floyd's Algorithm)");
            System.out.println("  11. View Full CircularLinkedList.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 11);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo();
                    case 2 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "createFromArray");
                        } else if (mode == 1) {
                            list = createFromArray(new int[]{5, 15, 25, 35});
                            list.display();
                        } else {
                            int[] vals = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                            list = createFromArray(vals);
                            list.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "iterate");
                            CodeViewer.viewMethod(SOURCE_PATH, "display");
                        } else {
                            list.display();
                            list.iterate();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "get");
                        } else if (mode == 1) {
                            CircularLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
                            demo.display();
                            System.out.println("  get(2) = " + demo.get(2));
                        } else {
                            int idx = InputHelper.readInt(scanner, "Enter index (0.." + Math.max(0, list.size() - 1) + "): ");
                            System.out.println("  get(" + idx + ") = " + list.get(idx));
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "find");
                        } else if (mode == 1) {
                            CircularLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
                            demo.display();
                            System.out.println("  find(30) -> index " + demo.find(30));
                            System.out.println("  find(99) -> index " + demo.find(99));
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter value to find: ");
                            int foundIdx = list.find(val);
                            System.out.println(foundIdx >= 0
                                    ? "  Found " + val + " at index " + foundIdx
                                    : "  " + val + " not found (-1).");
                        }
                    }
                    case 6 -> shouldPause = handleInsert(scanner, list);
                    case 7 -> shouldPause = handleDelete(scanner, list);
                    case 8 -> shouldPause = handleMerge(scanner, list);
                    case 9 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "reverse");
                        } else if (mode == 1) {
                            CircularLinkedList demo = createFromArray(new int[]{1, 2, 3, 4, 5});
                            System.out.print("  Before: ");
                            demo.display();
                            demo.reverse();
                            System.out.print("  After : ");
                            demo.display();
                        } else {
                            System.out.print("  Before: ");
                            list.display();
                            list.reverse();
                            System.out.print("  After : ");
                            list.display();
                        }
                    }
                    case 10 -> shouldPause = handleCycle(scanner, list);
                    case 11 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IndexOutOfBoundsException | NoSuchElementException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static boolean handleInsert(Scanner scanner, CircularLinkedList list) {
        MenuPrinter.printSubHeader("Insert Element");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "insertAtStart");
            CodeViewer.viewMethod(SOURCE_PATH, "insertAtEnd");
            CodeViewer.viewMethod(SOURCE_PATH, "insertAt");
            return true;
        }
        if (mode == 1) {
            CircularLinkedList demo = createFromArray(new int[]{20, 30});
            demo.display();
            demo.insertAtStart(10);
            demo.insertAtEnd(50);
            demo.insertAt(3, 40);
            System.out.println("  After insertAtStart(10), insertAtEnd(50), insertAt(3, 40):");
            demo.display();
            return true;
        }
        System.out.println("  [1] Insert at Start  [2] Insert at End  [3] Insert at Index");
        int op = InputHelper.readIntInRange(scanner, "Choose insertion type (1-3): ", 1, 3);
        int val = InputHelper.readInt(scanner, "Enter value to insert: ");
        if (op == 1) {
            list.insertAtStart(val);
        } else if (op == 2) {
            list.insertAtEnd(val);
        } else {
            int idx = InputHelper.readInt(scanner, "Enter index (0.." + list.size() + "): ");
            list.insertAt(idx, val);
        }
        list.display();
        return true;
    }

    private static boolean handleDelete(Scanner scanner, CircularLinkedList list) {
        MenuPrinter.printSubHeader("Delete Element");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "deleteFromStart");
            CodeViewer.viewMethod(SOURCE_PATH, "deleteFromEnd");
            CodeViewer.viewMethod(SOURCE_PATH, "deleteAt");
            CodeViewer.viewMethod(SOURCE_PATH, "deleteByValue");
            return true;
        }
        if (mode == 1) {
            CircularLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
            demo.display();
            System.out.println("  deleteFromStart() -> " + demo.deleteFromStart());
            System.out.println("  deleteFromEnd()   -> " + demo.deleteFromEnd());
            System.out.println("  deleteAt(1)       -> " + demo.deleteAt(1));
            System.out.println("  deleteByValue(40) -> " + demo.deleteByValue(40));
            demo.display();
            return true;
        }
        System.out.println("  [1] From Start  [2] From End  [3] By Index  [4] By Value");
        int op = InputHelper.readIntInRange(scanner, "Choose deletion type (1-4): ", 1, 4);
        if (op == 1) {
            System.out.println("  Deleted: " + list.deleteFromStart());
        } else if (op == 2) {
            System.out.println("  Deleted: " + list.deleteFromEnd());
        } else if (op == 3) {
            int idx = InputHelper.readInt(scanner, "Enter index: ");
            System.out.println("  Deleted: " + list.deleteAt(idx));
        } else {
            int val = InputHelper.readInt(scanner, "Enter value to delete: ");
            System.out.println(list.deleteByValue(val) ? "  Deleted first occurrence of " + val : "  Value not found.");
        }
        list.display();
        return true;
    }

    private static boolean handleMerge(Scanner scanner, CircularLinkedList list) {
        MenuPrinter.printSubHeader("Merge Circular Linked Lists");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "concat");
            CodeViewer.viewMethod(SOURCE_PATH, "mergeSorted");
            return true;
        }
        if (mode == 1) {
            CircularLinkedList l1 = createFromArray(new int[]{1, 4, 7});
            CircularLinkedList l2 = createFromArray(new int[]{2, 5, 8});
            System.out.println("  List 1:");
            l1.display();
            System.out.println("  List 2:");
            l2.display();
            System.out.println("  Concatenated:");
            l1.concat(l2).display();
            System.out.println("  Merge Sorted:");
            mergeSorted(l1, l2).display();
            return true;
        }
        System.out.println("  [1] Concatenate current list with another");
        System.out.println("  [2] Two-pointer sorted merge of two lists");
        int op = InputHelper.readIntInRange(scanner, "Choose merge type (1-2): ", 1, 2);
        if (op == 1) {
            int[] arr2 = InputHelper.readIntArray(scanner, "Enter elements for second list: ");
            list.concat(createFromArray(arr2)).display();
        } else {
            int[] arr1 = InputHelper.readIntArray(scanner, "Enter sorted first list: ");
            int[] arr2 = InputHelper.readIntArray(scanner, "Enter sorted second list: ");
            mergeSorted(createFromArray(arr1), createFromArray(arr2)).display();
        }
        return true;
    }

    private static boolean handleCycle(Scanner scanner, CircularLinkedList list) {
        MenuPrinter.printSubHeader("Cycle Integrity Check (Floyd's Algorithm)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "hasCycle");
            CodeViewer.viewMethod(SOURCE_PATH, "breakCycleForTest");
            CodeViewer.viewMethod(SOURCE_PATH, "restoreCycle");
            return true;
        }
        if (mode == 1) {
            CircularLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
            demo.display();
            System.out.println("  hasCycle() (intact): " + demo.hasCycle());
            demo.breakCycleForTest();
            demo.display();
            System.out.println("  hasCycle() (broken): " + demo.hasCycle());
            demo.restoreCycle();
            demo.display();
            System.out.println("  hasCycle() (restored): " + demo.hasCycle());
            return true;
        }
        System.out.println("  [1] Check hasCycle() on current list");
        System.out.println("  [2] Temporarily break cycle, check hasCycle(), and restore");
        int op = InputHelper.readIntInRange(scanner, "Choose option (1-2): ", 1, 2);
        if (op == 1) {
            System.out.println("  hasCycle() = " + list.hasCycle());
        } else {
            list.breakCycleForTest();
            list.display();
            System.out.println("  hasCycle() while broken = " + list.hasCycle());
            list.restoreCycle();
            list.display();
            System.out.println("  Restored. hasCycle() = " + list.hasCycle());
        }
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Circular Linked List");
        CircularLinkedList demo = createFromArray(new int[]{20, 30, 40});
        System.out.println("1. Created from [20, 30, 40]:");
        demo.display();

        System.out.println("\n2. Iterate:");
        demo.iterate();

        System.out.println("\n3. Get & Find:");
        System.out.println("   get(1) = " + demo.get(1) + ", find(40) = " + demo.find(40));

        System.out.println("\n4. Insert start(10), end(50), index 3 (35):");
        demo.insertAtStart(10);
        demo.insertAtEnd(50);
        demo.insertAt(3, 35);
        demo.display();

        System.out.println("\n5. Delete start, end, index 2, value 20:");
        System.out.println("   deleted start=" + demo.deleteFromStart()
                + ", end=" + demo.deleteFromEnd()
                + ", at(2)=" + demo.deleteAt(2)
                + ", byValue(20)=" + demo.deleteByValue(20));
        demo.display();

        System.out.println("\n6. Reverse:");
        demo.insertAtEnd(60);
        demo.insertAtEnd(70);
        demo.display();
        demo.reverse();
        demo.display();

        System.out.println("\n7. Merge Sorted [1, 5, 9] & [2, 6, 10]:");
        mergeSorted(createFromArray(new int[]{1, 5, 9}), createFromArray(new int[]{2, 6, 10})).display();

        System.out.println("\n8. Cycle Integrity Check:");
        System.out.println("   hasCycle() intact = " + demo.hasCycle());
        demo.breakCycleForTest();
        System.out.println("   hasCycle() broken = " + demo.hasCycle());
        demo.restoreCycle();
        System.out.println("   hasCycle() restored = " + demo.hasCycle());
    }
}

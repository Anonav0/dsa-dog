package com.dsa.linkedlists;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Pure-Java Singly Linked List implementation built from scratch without
 * {@code java.util.LinkedList}. Includes an interactive {@link #runMenu(Scanner)}
 * wired to {@link CodeViewer} for study and testing.
 */
public class SinglyLinkedList {

    private static final String SOURCE_PATH = "src/com/dsa/linkedlists/SinglyLinkedList.java";

    /**
     * Node of a singly linked list storing an integer payload and next pointer.
     */
    public static class Node {
        int data;
        Node next;

        Node(int data) {
            this.data = data;
        }
    }

    private Node head;
    private int size;

    /**
     * Constructs an empty singly linked list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public SinglyLinkedList() {
        this.head = null;
        this.size = 0;
    }

    /**
     * Creates a new {@code SinglyLinkedList} populated with elements from {@code arr}
     * in the same order.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr source array (if null or empty, returns an empty list)
     * @return newly constructed list
     */
    public static SinglyLinkedList createFromArray(int[] arr) {
        SinglyLinkedList list = new SinglyLinkedList();
        if (arr == null || arr.length == 0) {
            return list;
        }
        Node dummy = new Node(0);
        Node tail = dummy;
        for (int value : arr) {
            tail.next = new Node(value);
            tail = tail.next;
            list.size++;
        }
        list.head = dummy.next;
        return list;
    }

    /**
     * Prints all elements in {@code a -> b -> c -> null} format.
     * Safely stops if a test cycle is active so it never loops infinitely.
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
        while (curr != null && visited < size) {
            sb.append(curr.data).append(" -> ");
            curr = curr.next;
            visited++;
        }
        if (curr != null) {
            sb.append("[CYCLE back to ").append(curr.data).append("]");
        } else {
            sb.append("null");
        }
        System.out.println(sb);
    }

    /**
     * Iterates through the list and prints each index-value pair.
     * Cycle-safe up to {@code size} elements.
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
        while (curr != null && index < size) {
            System.out.println("  [" + index + "] = " + curr.data);
            curr = curr.next;
            index++;
        }
        if (curr != null) {
            System.out.println("  [!] Cycle detected at node value " + curr.data + "; iteration halted.");
        }
    }

    /**
     * Returns the element at the 0-based {@code index}.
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
     * Searches for the first occurrence of {@code value} and returns its 0-based index,
     * or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param value target integer
     * @return 0-based index, or {@code -1} if absent
     */
    public int find(int value) {
        Node curr = head;
        int index = 0;
        while (curr != null && index < size) {
            if (curr.data == value) {
                return index;
            }
            curr = curr.next;
            index++;
        }
        return -1;
    }

    /**
     * Inserts {@code value} at the beginning of the list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to insert
     */
    public void insertAtStart(int value) {
        Node newNode = new Node(value);
        newNode.next = head;
        head = newNode;
        size++;
    }

    /**
     * Inserts {@code value} at the end of the list.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param value element to insert
     */
    public void insertAtEnd(int value) {
        Node newNode = new Node(value);
        if (head == null) {
            head = newNode;
            size++;
            return;
        }
        Node curr = head;
        while (curr.next != null) {
            curr = curr.next;
        }
        curr.next = newNode;
        size++;
    }

    /**
     * Inserts {@code value} at the specified 0-based {@code index} ({@code 0 <= index <= size}).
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
     * Removes and returns the first element of the list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return removed value
     * @throws NoSuchElementException if the list is empty
     */
    public int deleteFromStart() {
        requireNonEmpty();
        int removed = head.data;
        head = head.next;
        size--;
        return removed;
    }

    /**
     * Removes and returns the last element of the list.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @return removed value
     * @throws NoSuchElementException if the list is empty
     */
    public int deleteFromEnd() {
        requireNonEmpty();
        if (head.next == null) {
            int removed = head.data;
            head = null;
            size--;
            return removed;
        }
        Node curr = head;
        while (curr.next.next != null) {
            curr = curr.next;
        }
        int removed = curr.next.data;
        curr.next = null;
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
     * @return {@code true} if an element was removed, {@code false} otherwise
     * @throws NoSuchElementException if the list is empty
     */
    public boolean deleteByValue(int value) {
        requireNonEmpty();
        if (head.data == value) {
            head = head.next;
            size--;
            return true;
        }
        Node prev = head;
        while (prev.next != null) {
            if (prev.next.data == value) {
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
        return head == null;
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
     * Returns a new {@code SinglyLinkedList} formed by concatenating {@code this}
     * followed by {@code other} without mutating either original list.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param other second list to append
     * @return new concatenated list
     * @throws IllegalArgumentException if {@code other} is null
     */
    public SinglyLinkedList concat(SinglyLinkedList other) {
        if (other == null) {
            throw new IllegalArgumentException("Other list cannot be null.");
        }
        SinglyLinkedList result = new SinglyLinkedList();
        Node dummy = new Node(0);
        Node tail = dummy;

        Node c1 = this.head;
        while (c1 != null) {
            tail.next = new Node(c1.data);
            tail = tail.next;
            result.size++;
            c1 = c1.next;
        }
        Node c2 = other.head;
        while (c2 != null) {
            tail.next = new Node(c2.data);
            tail = tail.next;
            result.size++;
            c2 = c2.next;
        }
        result.head = dummy.next;
        return result;
    }

    /**
     * Merges two sorted (non-decreasing) singly linked lists into a new sorted list
     * using the two-pointer technique without mutating either input list.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param list1 first sorted list
     * @param list2 second sorted list
     * @return newly allocated merged sorted list
     * @throws IllegalArgumentException if either list is null
     */
    public static SinglyLinkedList mergeSorted(SinglyLinkedList list1, SinglyLinkedList list2) {
        if (list1 == null || list2 == null) {
            throw new IllegalArgumentException("Input lists cannot be null.");
        }
        SinglyLinkedList merged = new SinglyLinkedList();
        Node dummy = new Node(0);
        Node tail = dummy;

        Node p1 = list1.head;
        Node p2 = list2.head;
        while (p1 != null && p2 != null) {
            if (p1.data <= p2.data) {
                tail.next = new Node(p1.data);
                p1 = p1.next;
            } else {
                tail.next = new Node(p2.data);
                p2 = p2.next;
            }
            tail = tail.next;
            merged.size++;
        }
        while (p1 != null) {
            tail.next = new Node(p1.data);
            tail = tail.next;
            merged.size++;
            p1 = p1.next;
        }
        while (p2 != null) {
            tail.next = new Node(p2.data);
            tail = tail.next;
            merged.size++;
            p2 = p2.next;
        }
        merged.head = dummy.next;
        return merged;
    }

    /**
     * Reverses the list in-place using iterative 3-pointer traversal ({@code prev}, {@code curr}, {@code next}).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void reverse() {
        Node prev = null;
        Node curr = head;
        while (curr != null) {
            Node next = curr.next;
            curr.next = prev;
            prev = curr;
            curr = next;
        }
        head = prev;
    }

    /**
     * Detects whether the list contains a cycle using Floyd's Tortoise and Hare algorithm.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @return {@code true} if a cycle exists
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
     * Links the tail node back to the node at 0-based {@code pos} to simulate a cycle for testing.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param pos 0-based target node index ({@code 0 <= pos < size})
     * @throws NoSuchElementException    if the list is empty
     * @throws IndexOutOfBoundsException if {@code pos} is out of bounds
     */
    public void createTestCycle(int pos) {
        requireNonEmpty();
        checkElementIndex(pos);
        if (hasCycle()) {
            removeCycle();
        }
        Node target = null;
        Node tail = head;
        int idx = 0;
        while (tail.next != null) {
            if (idx == pos) {
                target = tail;
            }
            tail = tail.next;
            idx++;
        }
        if (idx == pos) {
            target = tail;
        }
        tail.next = target;
    }

    /**
     * Removes an active cycle (if present) by locating the cycle entry point and unlinking
     * the preceding node's {@code next} pointer back to {@code null}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @return {@code true} if a cycle was found and removed, {@code false} otherwise
     */
    public boolean removeCycle() {
        Node slow = head;
        Node fast = head;
        boolean found = false;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {
                found = true;
                break;
            }
        }
        if (!found) {
            return false;
        }
        slow = head;
        if (slow == fast) {
            while (fast.next != slow) {
                fast = fast.next;
            }
            fast.next = null;
            return true;
        }
        while (slow.next != fast.next) {
            slow = slow.next;
            fast = fast.next;
        }
        fast.next = null;
        return true;
    }

    private void requireNonEmpty() {
        if (head == null) {
            throw new NoSuchElementException("SinglyLinkedList is empty.");
        }
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for size " + size + ".");
        }
    }

    /**
     * Interactive CLI sub-menu for Singly Linked List operations with Quick Demo,
     * Custom Input, and live {@link CodeViewer} support.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        SinglyLinkedList list = createFromArray(new int[]{10, 20, 30, 40});

        while (true) {
            MenuPrinter.printHeader("SINGLY LINKED LIST (com.dsa.linkedlists)");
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
            System.out.println("  10. Cycle Detection (Floyd's Algorithm)");
            System.out.println("  11. View Full SinglyLinkedList.java Source");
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
                            System.out.println("  Created demo list:");
                            list.display();
                        } else {
                            int[] vals = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                            list = createFromArray(vals);
                            System.out.println("  Created list:");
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
                            SinglyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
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
                            SinglyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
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
                            SinglyLinkedList demo = createFromArray(new int[]{1, 2, 3, 4, 5});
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

    private static boolean handleInsert(Scanner scanner, SinglyLinkedList list) {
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
            SinglyLinkedList demo = createFromArray(new int[]{20, 30});
            demo.display();
            demo.insertAtStart(10);
            System.out.println("  After insertAtStart(10):");
            demo.display();
            demo.insertAtEnd(50);
            System.out.println("  After insertAtEnd(50):");
            demo.display();
            demo.insertAt(3, 40);
            System.out.println("  After insertAt(3, 40):");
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

    private static boolean handleDelete(Scanner scanner, SinglyLinkedList list) {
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
            SinglyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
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

    private static boolean handleMerge(Scanner scanner, SinglyLinkedList list) {
        MenuPrinter.printSubHeader("Merge Singly Linked Lists");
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
            SinglyLinkedList l1 = createFromArray(new int[]{1, 4, 7});
            SinglyLinkedList l2 = createFromArray(new int[]{2, 5, 8});
            System.out.print("  List 1: ");
            l1.display();
            System.out.print("  List 2: ");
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
            SinglyLinkedList other = createFromArray(arr2);
            list.concat(other).display();
        } else {
            int[] arr1 = InputHelper.readIntArray(scanner, "Enter sorted first list: ");
            int[] arr2 = InputHelper.readIntArray(scanner, "Enter sorted second list: ");
            mergeSorted(createFromArray(arr1), createFromArray(arr2)).display();
        }
        return true;
    }

    private static boolean handleCycle(Scanner scanner, SinglyLinkedList list) {
        MenuPrinter.printSubHeader("Cycle Detection (Floyd's Tortoise & Hare)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "hasCycle");
            CodeViewer.viewMethod(SOURCE_PATH, "createTestCycle");
            CodeViewer.viewMethod(SOURCE_PATH, "removeCycle");
            return true;
        }
        if (mode == 1) {
            SinglyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
            demo.display();
            System.out.println("  hasCycle() initially: " + demo.hasCycle());
            demo.createTestCycle(1);
            System.out.println("  After createTestCycle(1):");
            demo.display();
            System.out.println("  hasCycle() now: " + demo.hasCycle());
            demo.removeCycle();
            System.out.println("  After removeCycle(): hasCycle() = " + demo.hasCycle());
            demo.display();
            return true;
        }
        System.out.println("  [1] Check hasCycle() on current list");
        System.out.println("  [2] Create test cycle at index pos, verify, and clean up");
        int op = InputHelper.readIntInRange(scanner, "Choose option (1-2): ", 1, 2);
        if (op == 1) {
            System.out.println("  hasCycle() = " + list.hasCycle());
        } else {
            int pos = InputHelper.readInt(scanner, "Enter cycle target index (0.." + Math.max(0, list.size() - 1) + "): ");
            list.createTestCycle(pos);
            list.display();
            System.out.println("  hasCycle() = " + list.hasCycle());
            list.removeCycle();
            System.out.println("  Cycle cleaned up. hasCycle() = " + list.hasCycle());
        }
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Singly Linked List");
        SinglyLinkedList demo = createFromArray(new int[]{20, 30, 40});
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
        System.out.print("   Before -> ");
        demo.display();
        demo.reverse();
        System.out.print("   After  -> ");
        demo.display();

        System.out.println("\n7. Merge Sorted [1, 5, 9] & [2, 6, 10]:");
        mergeSorted(createFromArray(new int[]{1, 5, 9}), createFromArray(new int[]{2, 6, 10})).display();

        System.out.println("\n8. Cycle Detection:");
        demo.createTestCycle(1);
        demo.display();
        System.out.println("   hasCycle() = " + demo.hasCycle());
        demo.removeCycle();
        System.out.println("   removeCycle() -> hasCycle() = " + demo.hasCycle());
        demo.display();
    }
}

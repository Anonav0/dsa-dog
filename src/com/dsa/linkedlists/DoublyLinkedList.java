package com.dsa.linkedlists;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Pure-Java Doubly Linked List implementation built from scratch without
 * {@code java.util.LinkedList}. Maintains {@code head}, {@code tail}, and {@code size}
 * and includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class DoublyLinkedList {

    private static final String SOURCE_PATH = "src/com/dsa/linkedlists/DoublyLinkedList.java";

    /**
     * Node of a doubly linked list storing an integer payload and {@code prev}/{@code next} pointers.
     */
    public static class Node {
        int data;
        Node prev;
        Node next;

        Node(int data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /**
     * Constructs an empty doubly linked list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public DoublyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Creates a new {@code DoublyLinkedList} populated with elements from {@code arr}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr source array (if null or empty, returns an empty list)
     * @return newly constructed doubly linked list
     */
    public static DoublyLinkedList createFromArray(int[] arr) {
        DoublyLinkedList list = new DoublyLinkedList();
        if (arr == null || arr.length == 0) {
            return list;
        }
        for (int value : arr) {
            list.insertAtEnd(value);
        }
        return list;
    }

    /**
     * Traverses from {@code head} to {@code tail} and prints {@code null <- 10 <-> 20 -> null}.
     * Cycle-safe up to {@code size} nodes.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void iterateForward() {
        if (head == null) {
            System.out.println("  Forward : (empty) -> null");
            return;
        }
        StringBuilder sb = new StringBuilder("  Forward : null <- ");
        Node curr = head;
        int visited = 0;
        while (curr != null && visited < size) {
            sb.append(curr.data);
            visited++;
            if (curr.next != null && visited < size) {
                sb.append(" <-> ");
            }
            curr = curr.next;
        }
        if (curr != null) {
            sb.append(" -> [CYCLE back to ").append(curr.data).append("]");
        } else {
            sb.append(" -> null");
        }
        System.out.println(sb);
    }

    /**
     * Traverses backward from {@code tail} to {@code head} using {@code prev} pointers.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void iterateBackward() {
        if (tail == null) {
            System.out.println("  Backward: (empty) -> null");
            return;
        }
        StringBuilder sb = new StringBuilder("  Backward: null <- ");
        Node curr = tail;
        int visited = 0;
        while (curr != null && visited < size) {
            sb.append(curr.data);
            visited++;
            if (curr.prev != null && visited < size) {
                sb.append(" <-> ");
            }
            curr = curr.prev;
        }
        sb.append(" -> null");
        System.out.println(sb);
    }

    /**
     * Returns the element at 0-based {@code index}.
     * Optimizes traversal by starting from {@code head} if {@code index < size / 2},
     * otherwise from {@code tail}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param index 0-based position ({@code 0 <= index < size})
     * @return value at {@code index}
     * @throws IndexOutOfBoundsException if {@code index} is out of range
     */
    public int get(int index) {
        return nodeAt(index).data;
    }

    /**
     * Searches for the first occurrence of {@code value} from {@code head} and returns
     * its 0-based index, or {@code -1} if absent.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     *
     * @param value target integer
     * @return 0-based index, or {@code -1} if not found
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
     * Inserts {@code value} at the start of the list.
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
        } else {
            newNode.next = head;
            head.prev = newNode;
            head = newNode;
        }
        size++;
    }

    /**
     * Inserts {@code value} at the end of the list using {@code tail}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to insert
     */
    public void insertAtEnd(int value) {
        Node newNode = new Node(value);
        if (tail == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }

    /**
     * Inserts {@code value} at 0-based {@code index} ({@code 0 <= index <= size}),
     * updating both {@code prev} and {@code next} links.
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
        Node target = nodeAt(index);
        Node prevNode = target.prev;
        Node newNode = new Node(value);
        newNode.prev = prevNode;
        newNode.next = target;
        prevNode.next = newNode;
        target.prev = newNode;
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
        if (head == tail) {
            head = null;
            tail = null;
        } else {
            head = head.next;
            head.prev = null;
        }
        size--;
        return removed;
    }

    /**
     * Removes and returns the last element of the list using {@code tail}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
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
            tail = tail.prev;
            tail.next = null;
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
        Node target = nodeAt(index);
        target.prev.next = target.next;
        target.next.prev = target.prev;
        size--;
        return target.data;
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
        Node curr = head;
        int visited = 0;
        while (curr != null && visited < size) {
            if (curr.data == value) {
                if (curr == head) {
                    deleteFromStart();
                } else if (curr == tail) {
                    deleteFromEnd();
                } else {
                    curr.prev.next = curr.next;
                    curr.next.prev = curr.prev;
                    size--;
                }
                return true;
            }
            curr = curr.next;
            visited++;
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
     * Returns a new {@code DoublyLinkedList} formed by concatenating {@code this}
     * followed by {@code other} with valid {@code prev}/{@code next} links and without
     * mutating either original list.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param other second list to append
     * @return new concatenated list
     * @throws IllegalArgumentException if {@code other} is null
     */
    public DoublyLinkedList concat(DoublyLinkedList other) {
        if (other == null) {
            throw new IllegalArgumentException("Other list cannot be null.");
        }
        DoublyLinkedList result = new DoublyLinkedList();
        Node curr = this.head;
        int count = 0;
        while (curr != null && count < this.size) {
            result.insertAtEnd(curr.data);
            curr = curr.next;
            count++;
        }
        curr = other.head;
        count = 0;
        while (curr != null && count < other.size) {
            result.insertAtEnd(curr.data);
            curr = curr.next;
            count++;
        }
        return result;
    }

    /**
     * Merges two sorted (non-decreasing) doubly linked lists into a new sorted
     * {@code DoublyLinkedList} with valid {@code prev}/{@code next} links.
     *
     * <p>Time Complexity: O(n + m), Space Complexity: O(n + m)
     *
     * @param list1 first sorted list
     * @param list2 second sorted list
     * @return newly allocated merged sorted list
     * @throws IllegalArgumentException if either list is null
     */
    public static DoublyLinkedList mergeSorted(DoublyLinkedList list1, DoublyLinkedList list2) {
        if (list1 == null || list2 == null) {
            throw new IllegalArgumentException("Input lists cannot be null.");
        }
        DoublyLinkedList merged = new DoublyLinkedList();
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
     * Reverses the doubly linked list in-place by swapping {@code prev} and {@code next}
     * on every node and then swapping {@code head} and {@code tail}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void reverse() {
        if (size <= 1) {
            return;
        }
        Node curr = head;
        while (curr != null) {
            Node temp = curr.next;
            curr.next = curr.prev;
            curr.prev = temp;
            curr = temp;
        }
        Node oldHead = head;
        head = tail;
        tail = oldHead;
    }

    /**
     * Detects whether a cycle exists along {@code next} pointers using
     * Floyd's Tortoise and Hare algorithm.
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
     * Links {@code tail.next} back to the node at 0-based {@code pos} to simulate a cycle for testing.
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
        removeCycle();
        Node target = nodeAt(pos);
        tail.next = target;
    }

    /**
     * Restores {@code tail.next = null} to remove any active test cycle.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if a cycle was present and removed
     */
    public boolean removeCycle() {
        if (tail != null && tail.next != null) {
            tail.next = null;
            return true;
        }
        return false;
    }

    private Node nodeAt(int index) {
        checkElementIndex(index);
        if (index < size / 2) {
            Node curr = head;
            for (int i = 0; i < index; i++) {
                curr = curr.next;
            }
            return curr;
        }
        Node curr = tail;
        for (int i = size - 1; i > index; i--) {
            curr = curr.prev;
        }
        return curr;
    }

    private void requireNonEmpty() {
        if (head == null) {
            throw new NoSuchElementException("DoublyLinkedList is empty.");
        }
    }

    private void checkElementIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for size " + size + ".");
        }
    }

    /**
     * Interactive CLI sub-menu for Doubly Linked List operations with Quick Demo,
     * Custom Input, and live {@link CodeViewer} support.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        DoublyLinkedList list = createFromArray(new int[]{10, 20, 30, 40});

        while (true) {
            MenuPrinter.printHeader("DOUBLY LINKED LIST (com.dsa.linkedlists)");
            list.iterateForward();
            System.out.println("  Size: " + list.size() + " | Empty: " + list.isEmpty());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Create from Array");
            System.out.println("   3. Iterate (Forward & Backward)");
            System.out.println("   4. Get Element by Index");
            System.out.println("   5. Find Element by Value");
            System.out.println("   6. Insert (Start / End / Index)");
            System.out.println("   7. Delete (Start / End / Index / Value)");
            System.out.println("   8. Merge Lists (Concat / Merge Sorted)");
            System.out.println("   9. Reverse List");
            System.out.println("  10. Cycle Detection (Floyd's Algorithm)");
            System.out.println("  11. View Full DoublyLinkedList.java Source");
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
                            list.iterateForward();
                        } else {
                            int[] vals = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                            list = createFromArray(vals);
                            list.iterateForward();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "iterateForward");
                            CodeViewer.viewMethod(SOURCE_PATH, "iterateBackward");
                        } else {
                            list.iterateForward();
                            list.iterateBackward();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "get");
                        } else if (mode == 1) {
                            DoublyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
                            demo.iterateForward();
                            System.out.println("  get(1) = " + demo.get(1) + " (from head)");
                            System.out.println("  get(4) = " + demo.get(4) + " (from tail)");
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
                            DoublyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40});
                            demo.iterateForward();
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
                            DoublyLinkedList demo = createFromArray(new int[]{1, 2, 3, 4, 5});
                            System.out.println("  Before:");
                            demo.iterateForward();
                            demo.reverse();
                            System.out.println("  After:");
                            demo.iterateForward();
                            demo.iterateBackward();
                        } else {
                            System.out.println("  Before:");
                            list.iterateForward();
                            list.reverse();
                            System.out.println("  After:");
                            list.iterateForward();
                            list.iterateBackward();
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

    private static boolean handleInsert(Scanner scanner, DoublyLinkedList list) {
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
            DoublyLinkedList demo = createFromArray(new int[]{20, 30});
            demo.iterateForward();
            demo.insertAtStart(10);
            demo.insertAtEnd(50);
            demo.insertAt(3, 40);
            System.out.println("  After insertAtStart(10), insertAtEnd(50), insertAt(3, 40):");
            demo.iterateForward();
            demo.iterateBackward();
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
        list.iterateForward();
        return true;
    }

    private static boolean handleDelete(Scanner scanner, DoublyLinkedList list) {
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
            DoublyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
            demo.iterateForward();
            System.out.println("  deleteFromStart() -> " + demo.deleteFromStart());
            System.out.println("  deleteFromEnd()   -> " + demo.deleteFromEnd());
            System.out.println("  deleteAt(1)       -> " + demo.deleteAt(1));
            System.out.println("  deleteByValue(40) -> " + demo.deleteByValue(40));
            demo.iterateForward();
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
        list.iterateForward();
        return true;
    }

    private static boolean handleMerge(Scanner scanner, DoublyLinkedList list) {
        MenuPrinter.printSubHeader("Merge Doubly Linked Lists");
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
            DoublyLinkedList l1 = createFromArray(new int[]{1, 4, 7});
            DoublyLinkedList l2 = createFromArray(new int[]{2, 5, 8});
            System.out.println("  List 1:");
            l1.iterateForward();
            System.out.println("  List 2:");
            l2.iterateForward();
            System.out.println("  Concatenated:");
            l1.concat(l2).iterateForward();
            System.out.println("  Merge Sorted:");
            DoublyLinkedList merged = mergeSorted(l1, l2);
            merged.iterateForward();
            merged.iterateBackward();
            return true;
        }
        System.out.println("  [1] Concatenate current list with another");
        System.out.println("  [2] Two-pointer sorted merge of two lists");
        int op = InputHelper.readIntInRange(scanner, "Choose merge type (1-2): ", 1, 2);
        if (op == 1) {
            int[] arr2 = InputHelper.readIntArray(scanner, "Enter elements for second list: ");
            list.concat(createFromArray(arr2)).iterateForward();
        } else {
            int[] arr1 = InputHelper.readIntArray(scanner, "Enter sorted first list: ");
            int[] arr2 = InputHelper.readIntArray(scanner, "Enter sorted second list: ");
            mergeSorted(createFromArray(arr1), createFromArray(arr2)).iterateForward();
        }
        return true;
    }

    private static boolean handleCycle(Scanner scanner, DoublyLinkedList list) {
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
            DoublyLinkedList demo = createFromArray(new int[]{10, 20, 30, 40, 50});
            demo.iterateForward();
            System.out.println("  hasCycle() initially: " + demo.hasCycle());
            demo.createTestCycle(1);
            System.out.println("  After createTestCycle(1):");
            demo.iterateForward();
            System.out.println("  hasCycle() now: " + demo.hasCycle());
            demo.removeCycle();
            System.out.println("  After removeCycle(): hasCycle() = " + demo.hasCycle());
            demo.iterateForward();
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
            list.iterateForward();
            System.out.println("  hasCycle() = " + list.hasCycle());
            list.removeCycle();
            System.out.println("  Cycle cleaned up. hasCycle() = " + list.hasCycle());
        }
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Doubly Linked List");
        DoublyLinkedList demo = createFromArray(new int[]{20, 30, 40});
        System.out.println("1. Created from [20, 30, 40]:");
        demo.iterateForward();
        demo.iterateBackward();

        System.out.println("\n2. Get (Head/Tail optimized) & Find:");
        System.out.println("   get(0)=" + demo.get(0) + ", get(2)=" + demo.get(2) + ", find(30)=" + demo.find(30));

        System.out.println("\n3. Insert start(10), end(50), index 3 (35):");
        demo.insertAtStart(10);
        demo.insertAtEnd(50);
        demo.insertAt(3, 35);
        demo.iterateForward();

        System.out.println("\n4. Delete start, end, index 2, value 20:");
        System.out.println("   deleted start=" + demo.deleteFromStart()
                + ", end=" + demo.deleteFromEnd()
                + ", at(2)=" + demo.deleteAt(2)
                + ", byValue(20)=" + demo.deleteByValue(20));
        demo.iterateForward();

        System.out.println("\n5. Reverse (prev/next pointer swap):");
        demo.insertAtEnd(60);
        demo.insertAtEnd(70);
        demo.iterateForward();
        demo.reverse();
        demo.iterateForward();
        demo.iterateBackward();

        System.out.println("\n6. Merge Sorted [1, 5, 9] & [2, 6, 10]:");
        DoublyLinkedList merged = mergeSorted(createFromArray(new int[]{1, 5, 9}), createFromArray(new int[]{2, 6, 10}));
        merged.iterateForward();

        System.out.println("\n7. Cycle Detection:");
        demo.createTestCycle(1);
        demo.iterateForward();
        System.out.println("   hasCycle() = " + demo.hasCycle());
        demo.removeCycle();
        System.out.println("   removeCycle() -> hasCycle() = " + demo.hasCycle());
        demo.iterateForward();
    }
}

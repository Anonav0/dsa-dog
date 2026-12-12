package com.dsa.queues;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Linked List-backed Queue implementation built from scratch using a custom
 * {@link Node} class. Supports both unbounded and bounded-capacity modes and
 * includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class LinkedListQueue {

    private static final String SOURCE_PATH = "src/com/dsa/queues/LinkedListQueue.java";

    /**
     * Singly linked node storing an integer payload and next pointer.
     */
    private static class Node {
        final int data;
        Node next;

        Node(int data) {
            this.data = data;
        }
    }

    private Node front;
    private Node rear;
    private int size;
    private final int maxCapacity;

    /**
     * Constructs an unbounded {@code LinkedListQueue} ({@code maxCapacity = Integer.MAX_VALUE}).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public LinkedListQueue() {
        this.front = null;
        this.rear = null;
        this.size = 0;
        this.maxCapacity = Integer.MAX_VALUE;
    }

    /**
     * Constructs a bounded {@code LinkedListQueue} with the given {@code maxCapacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param maxCapacity maximum number of elements (must be {@code > 0})
     * @throws IllegalArgumentException if {@code maxCapacity <= 0}
     */
    public LinkedListQueue(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive: " + maxCapacity);
        }
        this.front = null;
        this.rear = null;
        this.size = 0;
        this.maxCapacity = maxCapacity;
    }

    /**
     * Appends {@code value} at the rear of the queue.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to enqueue
     * @throws IllegalStateException if the queue has reached {@code maxCapacity}
     */
    public void enqueue(int value) {
        if (isFull()) {
            throw new IllegalStateException("Queue Overflow: reached max capacity (" + maxCapacity + ").");
        }
        Node newNode = new Node(value);
        if (rear == null) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    /**
     * Removes and returns the front element of the queue.
     * Resets {@code rear} to {@code null} when the last element is removed.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return dequeued front element
     * @throws IllegalStateException if the queue is empty
     */
    public int dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue Underflow: queue is empty.");
        }
        int removed = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return removed;
    }

    /**
     * Returns the front element without removing it.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return current front element
     * @throws IllegalStateException if the queue is empty
     */
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Queue is empty.");
        }
        return front.data;
    }

    /**
     * Checks whether the queue contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return front == null;
    }

    /**
     * Checks whether the queue has reached {@code maxCapacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if {@code size >= maxCapacity}
     */
    public boolean isFull() {
        return size >= maxCapacity;
    }

    /**
     * Returns the current number of elements in the queue.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return element count
     */
    public int size() {
        return size;
    }

    /**
     * Prints all nodes from {@code front} to {@code rear}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Queue is empty: []");
            return;
        }
        StringBuilder sb = new StringBuilder("  FRONT -> ");
        Node curr = front;
        while (curr != null) {
            sb.append(curr.data);
            if (curr.next != null) {
                sb.append(" -> ");
            }
            curr = curr.next;
        }
        sb.append(" <- REAR");
        System.out.println(sb);
    }

    /**
     * Interactive CLI sub-menu for {@link LinkedListQueue} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        LinkedListQueue queue = new LinkedListQueue(4);

        while (true) {
            MenuPrinter.printHeader("LINKED LIST QUEUE (com.dsa.queues)");
            queue.display();
            System.out.println("  Size: " + queue.size() + " | Empty: " + queue.isEmpty() + " | Full: " + queue.isFull());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Enqueue");
            System.out.println("   3. Dequeue");
            System.out.println("   4. Peek");
            System.out.println("   5. IsEmpty");
            System.out.println("   6. IsFull");
            System.out.println("   7. Size");
            System.out.println("   8. Create New Queue (Bounded or Unbounded)");
            System.out.println("   9. View Full LinkedListQueue.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 9);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo();
                    case 2 -> shouldPause = handleEnqueue(scanner, queue);
                    case 3 -> shouldPause = handleDequeue(scanner, queue);
                    case 4 -> shouldPause = handlePeek(scanner, queue);
                    case 5 -> shouldPause = handleCheck(scanner, "IsEmpty", queue.isEmpty(), "isEmpty");
                    case 6 -> shouldPause = handleCheck(scanner, "IsFull", queue.isFull(), "isFull");
                    case 7 -> shouldPause = handleCheck(scanner, "Size", queue.size(), "size");
                    case 8 -> {
                        int cap = InputHelper.readInt(scanner, "Enter positive capacity (or 0 for unbounded): ");
                        if (cap == 0) {
                            queue = new LinkedListQueue();
                            System.out.println("  Created unbounded LinkedListQueue.");
                        } else {
                            queue = new LinkedListQueue(cap);
                            System.out.println("  Created bounded LinkedListQueue with capacity " + cap + ".");
                        }
                    }
                    case 9 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private static boolean handleEnqueue(Scanner scanner, LinkedListQueue queue) {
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
            LinkedListQueue demo = new LinkedListQueue(3);
            demo.enqueue(10);
            demo.enqueue(20);
            demo.enqueue(30);
            demo.display();
            System.out.println("  isFull() = " + demo.isFull());
            return true;
        }
        int val = InputHelper.readInt(scanner, "Enter value to enqueue: ");
        queue.enqueue(val);
        queue.display();
        return true;
    }

    private static boolean handleDequeue(Scanner scanner, LinkedListQueue queue) {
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
            LinkedListQueue demo = new LinkedListQueue(3);
            demo.enqueue(10);
            demo.enqueue(20);
            demo.display();
            System.out.println("  dequeue() -> " + demo.dequeue());
            demo.display();
            return true;
        }
        System.out.println("  dequeue() -> " + queue.dequeue());
        queue.display();
        return true;
    }

    private static boolean handlePeek(Scanner scanner, LinkedListQueue queue) {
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
            LinkedListQueue demo = new LinkedListQueue();
            demo.enqueue(100);
            demo.enqueue(200);
            demo.display();
            System.out.println("  peek() -> " + demo.peek());
            return true;
        }
        System.out.println("  peek() -> " + queue.peek());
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
        MenuPrinter.printSubHeader("Full Quick Demo: LinkedListQueue (capacity = 3)");
        LinkedListQueue demo = new LinkedListQueue(3);
        System.out.println("1. Initially: isEmpty=" + demo.isEmpty() + ", isFull=" + demo.isFull() + ", size=" + demo.size());

        System.out.println("\n2. Enqueue 10, 20, 30:");
        demo.enqueue(10);
        demo.enqueue(20);
        demo.enqueue(30);
        demo.display();
        System.out.println("   isFull=" + demo.isFull() + ", peek=" + demo.peek());

        try {
            System.out.println("\n3. Attempt enqueue(40) on bounded full queue:");
            demo.enqueue(40);
        } catch (IllegalStateException ex) {
            System.out.println("   Caught expected overflow -> " + ex.getMessage());
        }

        System.out.println("\n4. Dequeue all elements (verifying rear reset on last element):");
        while (!demo.isEmpty()) {
            System.out.println("   dequeue() -> " + demo.dequeue());
        }
        demo.display();
        System.out.println("   isEmpty=" + demo.isEmpty() + ", size=" + demo.size());

        System.out.println("\n5. Re-enqueue 99 after emptying:");
        demo.enqueue(99);
        demo.display();
    }
}

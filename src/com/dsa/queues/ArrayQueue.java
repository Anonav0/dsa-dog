package com.dsa.queues;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Circular array-backed Queue implementation built from scratch without
 * {@code java.util.Queue} or {@code java.util.ArrayDeque}.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class ArrayQueue {

    private static final String SOURCE_PATH = "src/com/dsa/queues/ArrayQueue.java";

    private final int[] data;
    private final int capacity;
    private int front;
    private int rear;
    private int size;

    /**
     * Constructs an empty circular {@code ArrayQueue} with the given {@code capacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(n) where {@code n = capacity}
     *
     * @param capacity maximum number of elements (must be {@code > 0})
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public ArrayQueue(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Queue capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.data = new int[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    /**
     * Inserts {@code value} at the rear of the circular queue.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to enqueue
     * @throws IllegalStateException if the queue is full
     */
    public void enqueue(int value) {
        if (isFull()) {
            throw new IllegalStateException("Queue Overflow: cannot enqueue " + value + " (capacity " + capacity + ").");
        }
        rear = (rear + 1) % capacity;
        data[rear] = value;
        size++;
    }

    /**
     * Removes and returns the front element of the circular queue.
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
        int removed = data[front];
        front = (front + 1) % capacity;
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
        return data[front];
    }

    /**
     * Checks whether the queue contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Checks whether the queue has reached its maximum capacity.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if full
     */
    public boolean isFull() {
        return size == capacity;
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
     * Prints elements in logical FIFO order from {@code front} for {@code size} steps,
     * along with the underlying circular indices.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Queue is empty: [] (front=" + front + ", rear=" + rear + ")");
            return;
        }
        StringBuilder sb = new StringBuilder("  FRONT -> ");
        for (int i = 0; i < size; i++) {
            int idx = (front + i) % capacity;
            sb.append("[").append(data[idx]).append("]");
            if (i < size - 1) {
                sb.append(" -> ");
            }
        }
        sb.append(" <- REAR  (front=").append(front).append(", rear=").append(rear).append(")");
        System.out.println(sb);
    }

    /**
     * Interactive CLI sub-menu for {@link ArrayQueue} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        ArrayQueue queue = new ArrayQueue(4);

        while (true) {
            MenuPrinter.printHeader("CIRCULAR ARRAY QUEUE (com.dsa.queues)");
            queue.display();
            System.out.println("  Size: " + queue.size() + " | Empty: " + queue.isEmpty() + " | Full: " + queue.isFull());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Circular Wrap-Around)");
            System.out.println("   2. Enqueue");
            System.out.println("   3. Dequeue");
            System.out.println("   4. Peek");
            System.out.println("   5. IsEmpty");
            System.out.println("   6. IsFull");
            System.out.println("   7. Size");
            System.out.println("   8. Create New Queue (Custom Capacity)");
            System.out.println("   9. View Full ArrayQueue.java Source");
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
                        int cap = InputHelper.readInt(scanner, "Enter positive capacity: ");
                        queue = new ArrayQueue(cap);
                        System.out.println("  Created ArrayQueue with capacity " + cap + ".");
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

    private static boolean handleEnqueue(Scanner scanner, ArrayQueue queue) {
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
            ArrayQueue demo = new ArrayQueue(3);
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

    private static boolean handleDequeue(Scanner scanner, ArrayQueue queue) {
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
            ArrayQueue demo = new ArrayQueue(3);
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

    private static boolean handlePeek(Scanner scanner, ArrayQueue queue) {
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
            ArrayQueue demo = new ArrayQueue(3);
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
        MenuPrinter.printSubHeader("Full Quick Demo: Circular ArrayQueue (capacity = 3)");
        ArrayQueue demo = new ArrayQueue(3);
        System.out.println("1. Initially: isEmpty=" + demo.isEmpty() + ", isFull=" + demo.isFull() + ", size=" + demo.size());

        System.out.println("\n2. Enqueue 10, 20, 30:");
        demo.enqueue(10);
        demo.enqueue(20);
        demo.enqueue(30);
        demo.display();
        System.out.println("   isFull=" + demo.isFull() + ", peek=" + demo.peek());

        try {
            System.out.println("\n3. Attempt enqueue(40) on full queue:");
            demo.enqueue(40);
        } catch (IllegalStateException ex) {
            System.out.println("   Caught expected overflow -> " + ex.getMessage());
        }

        System.out.println("\n4. Dequeue two elements to free slots at the front:");
        System.out.println("   dequeue() -> " + demo.dequeue());
        System.out.println("   dequeue() -> " + demo.dequeue());
        demo.display();

        System.out.println("\n5. Enqueue 40 and 50 (demonstrating circular wrap-around of rear):");
        demo.enqueue(40);
        demo.enqueue(50);
        demo.display();
        System.out.println("   size=" + demo.size() + ", isFull=" + demo.isFull());

        System.out.println("\n6. Dequeue remaining elements:");
        while (!demo.isEmpty()) {
            System.out.println("   dequeue() -> " + demo.dequeue());
        }
        demo.display();
    }
}

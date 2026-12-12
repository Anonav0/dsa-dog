package com.dsa.stacks;

/**
 * Fixed-capacity array-backed Stack implementation built from scratch
 * without using {@code java.util.Stack} or {@code java.util.ArrayDeque}.
 */
public class ArrayStack {

    private final int[] data;
    private final int capacity;
    private int top;

    /**
     * Constructs an empty {@code ArrayStack} with the given fixed {@code capacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(n) where {@code n = capacity}
     *
     * @param capacity maximum number of elements (must be {@code > 0})
     * @throws IllegalArgumentException if {@code capacity <= 0}
     */
    public ArrayStack(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Stack capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.data = new int[capacity];
        this.top = -1;
    }

    /**
     * Pushes {@code value} onto the top of the stack.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to push
     * @throws IllegalStateException if the stack is full
     */
    public void push(int value) {
        if (isFull()) {
            throw new IllegalStateException("Stack Overflow: cannot push " + value + " (capacity " + capacity + ").");
        }
        data[++top] = value;
    }

    /**
     * Removes and returns the top element of the stack.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return popped top element
     * @throws IllegalStateException if the stack is empty
     */
    public int pop() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack Underflow: stack is empty.");
        }
        return data[top--];
    }

    /**
     * Returns the top element without removing it.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return current top element
     * @throws IllegalStateException if the stack is empty
     */
    public int peek() {
        if (isEmpty()) {
            throw new IllegalStateException("Stack is empty.");
        }
        return data[top];
    }

    /**
     * Checks whether the stack contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return top == -1;
    }

    /**
     * Checks whether the stack has reached its maximum capacity.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if full
     */
    public boolean isFull() {
        return top == capacity - 1;
    }

    /**
     * Returns the current number of elements in the stack.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return element count
     */
    public int size() {
        return top + 1;
    }

    /**
     * Prints the stack elements from top to bottom.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Stack is empty: []");
            return;
        }
        StringBuilder sb = new StringBuilder("  TOP -> ");
        for (int i = top; i >= 0; i--) {
            sb.append("[").append(data[i]).append("]");
            if (i > 0) {
                sb.append(" -> ");
            }
        }
        System.out.println(sb);
    }
}

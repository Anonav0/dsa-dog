package com.dsa.stacks;

/**
 * Linked List-backed Stack implementation built from scratch using a custom
 * {@link Node} class. Supports both unbounded and bounded-capacity modes.
 */
public class LinkedListStack {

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

    private Node top;
    private int size;
    private final int maxCapacity;

    /**
     * Constructs an unbounded {@code LinkedListStack} ({@code maxCapacity = Integer.MAX_VALUE}).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public LinkedListStack() {
        this.top = null;
        this.size = 0;
        this.maxCapacity = Integer.MAX_VALUE;
    }

    /**
     * Constructs a bounded {@code LinkedListStack} with the given {@code maxCapacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param maxCapacity maximum number of elements (must be {@code > 0})
     * @throws IllegalArgumentException if {@code maxCapacity <= 0}
     */
    public LinkedListStack(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("Stack capacity must be positive: " + maxCapacity);
        }
        this.top = null;
        this.size = 0;
        this.maxCapacity = maxCapacity;
    }

    /**
     * Pushes {@code value} onto the top of the stack by prepending a new node.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value element to push
     * @throws IllegalStateException if the stack has reached {@code maxCapacity}
     */
    public void push(int value) {
        if (isFull()) {
            throw new IllegalStateException("Stack Overflow: reached max capacity (" + maxCapacity + ").");
        }
        Node newNode = new Node(value);
        newNode.next = top;
        top = newNode;
        size++;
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
        int removed = top.data;
        top = top.next;
        size--;
        return removed;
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
        return top.data;
    }

    /**
     * Checks whether the stack contains zero elements.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return top == null;
    }

    /**
     * Checks whether the stack has reached {@code maxCapacity}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if {@code size >= maxCapacity}
     */
    public boolean isFull() {
        return size >= maxCapacity;
    }

    /**
     * Returns the current number of elements in the stack.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return element count
     */
    public int size() {
        return size;
    }

    /**
     * Prints the stack nodes from {@code top} down to {@code null}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(1)
     */
    public void display() {
        if (isEmpty()) {
            System.out.println("  Stack is empty: []");
            return;
        }
        StringBuilder sb = new StringBuilder("  TOP -> ");
        Node curr = top;
        while (curr != null) {
            sb.append("[").append(curr.data).append("] -> ");
            curr = curr.next;
        }
        sb.append("null");
        System.out.println(sb);
    }
}

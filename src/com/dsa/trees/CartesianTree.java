package com.dsa.trees;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Min-Cartesian Tree implementation built from scratch in {@code O(n)}
 * time using a monotonic stack. Satisfies both the min-heap property and the
 * in-order sequence property. Includes {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class CartesianTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/CartesianTree.java";

    /**
     * Cartesian Tree node storing an integer key and left/right child pointers.
     */
    public static class Node {
        final int data;
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code CartesianTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public CartesianTree() {
        this.root = null;
    }

    /**
     * Builds the Min-Cartesian Tree in {@code O(n)} linear time using a monotonic stack.
     * Popped larger nodes become the new node's {@code left} child; the new node becomes
     * the {@code right} child of the remaining stack top.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param arr input array (if null or empty, clears tree)
     */
    public void buildFromArray(int[] arr) {
        if (arr == null || arr.length == 0) {
            this.root = null;
            return;
        }
        Node[] stack = new Node[arr.length];
        int top = -1;

        for (int value : arr) {
            Node node = new Node(value);
            Node lastPopped = null;
            while (top >= 0 && stack[top].data > node.data) {
                lastPopped = stack[top--];
            }
            node.left = lastPopped;
            if (top >= 0) {
                stack[top].right = node;
            }
            stack[++top] = node;
        }
        this.root = stack[0];
    }

    /**
     * Prints the In-Order traversal (reproduces the original input array).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void inOrder() {
        System.out.print("  In-Order : ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        inOrderRec(root);
        System.out.println();
    }

    /**
     * Prints the Pre-Order traversal (Root -> Left -> Right).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void preOrder() {
        System.out.print("  Pre-Order: ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        preOrderRec(root);
        System.out.println();
    }

    /**
     * Prints an indented ASCII representation of the Cartesian Tree.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void display() {
        if (root == null) {
            System.out.println("  [Cartesian Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private void inOrderRec(Node node) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left);
        System.out.print(node.data + " ");
        inOrderRec(node.right);
    }

    private void preOrderRec(Node node) {
        if (node == null) {
            return;
        }
        System.out.print(node.data + " ");
        preOrderRec(node.left);
        preOrderRec(node.right);
    }

    private void displayRec(Node node, int level) {
        if (node == null) {
            return;
        }
        displayRec(node.right, level + 1);
        System.out.println("  " + "    ".repeat(level) + node.data);
        displayRec(node.left, level + 1);
    }

    /**
     * Interactive CLI sub-menu for {@link CartesianTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        CartesianTree tree = new CartesianTree();
        tree.buildFromArray(new int[]{9, 3, 7, 1, 8, 12, 10, 20, 15, 18, 5});

        while (true) {
            MenuPrinter.printHeader("CARTESIAN TREE — MIN-HEAP + IN-ORDER (com.dsa.trees)");
            tree.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Build from Array");
            System.out.println("   3. Traversals (In-Order & Pre-Order)");
            System.out.println("   4. View Full CartesianTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            switch (choice) {
                case 1 -> runFullQuickDemo();
                case 2 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "buildFromArray");
                    } else if (mode == 1) {
                        int[] sample = {5, 10, 40, 30, 28};
                        CartesianTree demo = new CartesianTree();
                        demo.buildFromArray(sample);
                        System.out.println("  Input: " + ArrayOps.format(sample));
                        demo.display();
                        demo.inOrder();
                    } else {
                        int[] arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                        tree.buildFromArray(arr);
                        tree.display();
                        tree.inOrder();
                    }
                }
                case 3 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "inOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
                    } else {
                        tree.inOrder();
                        tree.preOrder();
                    }
                }
                case 4 -> CodeViewer.viewFile(SOURCE_PATH);
                default -> System.out.println("  [!] Unknown option.");
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Min-Cartesian Tree");
        int[] sample = {9, 3, 7, 1, 8, 12, 10, 20, 15, 18, 5};
        System.out.println("  Original Array: " + ArrayOps.format(sample));
        CartesianTree demo = new CartesianTree();
        demo.buildFromArray(sample);
        demo.display();
        demo.inOrder();
        demo.preOrder();
    }
}

package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java general N-ary Tree implementation with dynamic child lists,
 * properties (height, depth, degree), traversals, and an interactive
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class NaryTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/NaryTree.java";

    /**
     * N-ary tree node storing an integer value and a list of child nodes.
     */
    public static class Node {
        int data;
        final List<Node> children = new ArrayList<>();

        Node(int data) {
            this.data = data;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code NaryTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public NaryTree() {
        this.root = null;
    }

    /**
     * Creates or resets the root node to {@code value}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param value root value
     */
    public void setRoot(int value) {
        this.root = new Node(value);
    }

    /**
     * Inserts {@code childVal} as a child of the first node matching {@code parentVal} (via BFS).
     * Returns {@code false} if the tree is empty or {@code parentVal} is not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param parentVal parent node value
     * @param childVal  new child value
     * @return {@code true} if inserted, {@code false} if parent not found
     */
    public boolean insert(int parentVal, int childVal) {
        if (root == null) {
            return false;
        }
        Node parent = findNode(parentVal);
        if (parent == null) {
            return false;
        }
        parent.children.add(new Node(childVal));
        return true;
    }

    /**
     * Deletes the first node matching {@code value}. If non-root, its children are
     * adopted by its parent. If deleting the root, its first child is promoted to root
     * and the remaining children become children of the new root.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param value node value to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int value) {
        if (root == null) {
            return false;
        }
        if (root.data == value) {
            if (root.children.isEmpty()) {
                root = null;
            } else {
                Node newRoot = root.children.get(0);
                for (int i = 1; i < root.children.size(); i++) {
                    newRoot.children.add(root.children.get(i));
                }
                root = newRoot;
            }
            return true;
        }

        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            for (int i = 0; i < curr.children.size(); i++) {
                Node child = curr.children.get(i);
                if (child.data == value) {
                    curr.children.remove(i);
                    curr.children.addAll(i, child.children);
                    return true;
                }
                queue.offer(child);
            }
        }
        return false;
    }

    /**
     * Returns the height of the N-ary tree in edges ({@code -1} if empty, {@code 0} for root only).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     *
     * @return height in edges
     */
    public int height() {
        return heightRec(root);
    }

    private int heightRec(Node node) {
        if (node == null) {
            return -1;
        }
        if (node.children.isEmpty()) {
            return 0;
        }
        int maxChild = 0;
        for (Node child : node.children) {
            maxChild = Math.max(maxChild, heightRec(child));
        }
        return 1 + maxChild;
    }

    /**
     * Returns the depth (edges from {@code root}) of {@code value}, or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param value target value
     * @return depth in edges, or {@code -1} if absent
     */
    public int depth(int value) {
        if (root == null) {
            return -1;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);
        int level = 0;
        while (!queue.isEmpty()) {
            int count = queue.size();
            for (int i = 0; i < count; i++) {
                Node curr = queue.poll();
                if (curr.data == value) {
                    return level;
                }
                for (Node child : curr.children) {
                    queue.offer(child);
                }
            }
            level++;
        }
        return -1;
    }

    /**
     * Returns the number of direct children of {@code value}, or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param value target value
     * @return child count, or {@code -1} if absent
     */
    public int degree(int value) {
        Node node = findNode(value);
        return node == null ? -1 : node.children.size();
    }

    /**
     * Prints Pre-Order traversal (Root -> Children left-to-right).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void preOrder() {
        System.out.print("  Pre-Order  : ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        preOrderRec(root);
        System.out.println();
    }

    /**
     * Prints Post-Order traversal (Children -> Root).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void postOrder() {
        System.out.print("  Post-Order : ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        postOrderRec(root);
        System.out.println();
    }

    /**
     * Prints Level-Order (BFS) traversal.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     */
    public void levelOrder() {
        System.out.print("  Level-Order: ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            System.out.print(curr.data + " ");
            for (Node child : curr.children) {
                queue.offer(child);
            }
        }
        System.out.println();
    }

    /**
     * Prints an indented hierarchy representation of the N-ary tree.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void displayTree() {
        if (root == null) {
            System.out.println("  [N-ary Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private Node findNode(int value) {
        if (root == null) {
            return null;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            Node curr = queue.poll();
            if (curr.data == value) {
                return curr;
            }
            for (Node child : curr.children) {
                queue.offer(child);
            }
        }
        return null;
    }

    private void preOrderRec(Node node) {
        System.out.print(node.data + " ");
        for (Node child : node.children) {
            preOrderRec(child);
        }
    }

    private void postOrderRec(Node node) {
        for (Node child : node.children) {
            postOrderRec(child);
        }
        System.out.print(node.data + " ");
    }

    private void displayRec(Node node, int level) {
        System.out.println("  " + "  ".repeat(level) + "+-- " + node.data);
        for (Node child : node.children) {
            displayRec(child, level + 1);
        }
    }

    /**
     * Interactive CLI sub-menu for {@link NaryTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        NaryTree tree = createSampleTree();

        while (true) {
            MenuPrinter.printHeader("N-ARY TREE (com.dsa.trees)");
            tree.displayTree();
            System.out.println("  Height: " + tree.height());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Set Root");
            System.out.println("   3. Insert Child under Parent");
            System.out.println("   4. Delete Node");
            System.out.println("   5. Properties (Height / Depth / Degree)");
            System.out.println("   6. Traversals (Pre / Post / Level-Order)");
            System.out.println("   7. View Full NaryTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 7);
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
                        CodeViewer.viewMethod(SOURCE_PATH, "setRoot");
                    } else {
                        int r = (mode == 1) ? 100 : InputHelper.readInt(scanner, "Enter new root value: ");
                        tree.setRoot(r);
                        tree.displayTree();
                    }
                }
                case 3 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "insert");
                    } else if (mode == 1) {
                        NaryTree demo = createSampleTree();
                        demo.insert(3, 99);
                        demo.displayTree();
                    } else {
                        int p = InputHelper.readInt(scanner, "Enter parent value: ");
                        int c = InputHelper.readInt(scanner, "Enter child value: ");
                        System.out.println(tree.insert(p, c) ? "  Inserted " + c + " under " + p + "."
                                : "  Parent " + p + " not found (or tree empty).");
                        tree.displayTree();
                    }
                }
                case 4 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "delete");
                    } else if (mode == 1) {
                        NaryTree demo = createSampleTree();
                        System.out.println("  Deleting 2 (children 5, 6 adopted by 1):");
                        demo.delete(2);
                        demo.displayTree();
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter value to delete: ");
                        System.out.println(tree.delete(val) ? "  Deleted " + val + "." : "  Value not found.");
                        tree.displayTree();
                    }
                }
                case 5 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "height");
                        CodeViewer.viewMethod(SOURCE_PATH, "depth");
                        CodeViewer.viewMethod(SOURCE_PATH, "degree");
                    } else {
                        NaryTree target = (mode == 1) ? createSampleTree() : tree;
                        int val = (mode == 1) ? 2 : InputHelper.readInt(scanner, "Enter node value: ");
                        System.out.println("  height()         = " + target.height());
                        System.out.println("  depth(" + val + ")  = " + target.depth(val));
                        System.out.println("  degree(" + val + ") = " + target.degree(val));
                    }
                }
                case 6 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "postOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "levelOrder");
                    } else {
                        NaryTree target = (mode == 1) ? createSampleTree() : tree;
                        target.preOrder();
                        target.postOrder();
                        target.levelOrder();
                    }
                }
                case 7 -> CodeViewer.viewFile(SOURCE_PATH);
                default -> System.out.println("  [!] Unknown option.");
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: N-ary Tree");
        NaryTree demo = createSampleTree();
        demo.displayTree();

        System.out.println("\nTraversals:");
        demo.preOrder();
        demo.postOrder();
        demo.levelOrder();

        System.out.println("\nProperties:");
        System.out.println("  height()=" + demo.height() + ", depth(6)=" + demo.depth(6)
                + ", degree(1)=" + demo.degree(1));

        System.out.println("\nDeleting 2 (children 5, 6 adopted by parent 1):");
        demo.delete(2);
        demo.displayTree();
    }

    private static NaryTree createSampleTree() {
        NaryTree t = new NaryTree();
        t.setRoot(1);
        t.insert(1, 2);
        t.insert(1, 3);
        t.insert(1, 4);
        t.insert(2, 5);
        t.insert(2, 6);
        t.insert(4, 7);
        return t;
    }
}

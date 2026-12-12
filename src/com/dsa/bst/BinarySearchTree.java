package com.dsa.bst;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Binary Search Tree (BST) implementation built from scratch.
 * Duplicate values are ignored on insertion. Includes an interactive
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class BinarySearchTree {

    private static final String SOURCE_PATH = "src/com/dsa/bst/BinarySearchTree.java";

    /**
     * BST node storing an integer key and left/right child pointers.
     */
    public static class Node {
        int data;
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code BinarySearchTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public BinarySearchTree() {
        this.root = null;
    }

    /**
     * Clears the current tree and inserts elements sequentially from {@code arr}.
     *
     * <p>Time Complexity: O(n log n) average, O(n^2) worst; Space Complexity: O(n)
     *
     * @param arr array of keys to insert
     */
    public void buildFromArray(int[] arr) {
        root = null;
        if (arr == null) {
            return;
        }
        for (int value : arr) {
            insert(value);
        }
    }

    /**
     * Inserts {@code value} into the BST. Duplicate values are ignored cleanly.
     *
     * <p>Time Complexity: O(h) where {@code h} is tree height; Space Complexity: O(1)
     *
     * @param value key to insert
     */
    public void insert(int value) {
        if (root == null) {
            root = new Node(value);
            return;
        }
        Node curr = root;
        while (true) {
            if (value == curr.data) {
                return; // ignore duplicate
            } else if (value < curr.data) {
                if (curr.left == null) {
                    curr.left = new Node(value);
                    return;
                }
                curr = curr.left;
            } else {
                if (curr.right == null) {
                    curr.right = new Node(value);
                    return;
                }
                curr = curr.right;
            }
        }
    }

    /**
     * Deletes {@code value} from the BST, handling 0-child, 1-child, and 2-child
     * (in-order successor replacement) cases.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(h) recursion stack
     *
     * @param value key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int value) {
        boolean[] deleted = {false};
        root = deleteRec(root, value, deleted);
        return deleted[0];
    }

    private Node deleteRec(Node node, int value, boolean[] deleted) {
        if (node == null) {
            return null;
        }
        if (value < node.data) {
            node.left = deleteRec(node.left, value, deleted);
        } else if (value > node.data) {
            node.right = deleteRec(node.right, value, deleted);
        } else {
            deleted[0] = true;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            Node successor = minNode(node.right);
            node.data = successor.data;
            node.right = deleteRec(node.right, successor.data, new boolean[1]);
        }
        return node;
    }

    /**
     * Searches for {@code value} in the BST.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(1)
     *
     * @param value key to find
     * @return {@code true} if present
     */
    public boolean search(int value) {
        Node curr = root;
        while (curr != null) {
            if (value == curr.data) {
                return true;
            }
            curr = value < curr.data ? curr.left : curr.right;
        }
        return false;
    }

    /**
     * Prints the In-Order traversal (sorted ascending order).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void inOrder() {
        System.out.print("  In-Order  : ");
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
        System.out.print("  Pre-Order : ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        preOrderRec(root);
        System.out.println();
    }

    /**
     * Prints the Post-Order traversal (Left -> Right -> Root).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void postOrder() {
        System.out.print("  Post-Order: ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        postOrderRec(root);
        System.out.println();
    }

    /**
     * Returns the minimum key in the BST.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(1)
     *
     * @return minimum key
     * @throws IllegalStateException if the BST is empty
     */
    public int findMin() {
        if (root == null) {
            throw new IllegalStateException("BST is empty.");
        }
        return minNode(root).data;
    }

    /**
     * Returns the maximum key in the BST.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(1)
     *
     * @return maximum key
     * @throws IllegalStateException if the BST is empty
     */
    public int findMax() {
        if (root == null) {
            throw new IllegalStateException("BST is empty.");
        }
        Node curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.data;
    }

    /**
     * Returns the in-order predecessor of {@code value} (largest key strictly smaller
     * than {@code value}), or {@code null} if none exists.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(1)
     *
     * @param value reference key
     * @return predecessor key, or {@code null}
     */
    public Integer findPredecessor(int value) {
        Node curr = root;
        Integer predecessor = null;
        while (curr != null) {
            if (curr.data < value) {
                predecessor = curr.data;
                curr = curr.right;
            } else {
                curr = curr.left;
            }
        }
        return predecessor;
    }

    /**
     * Returns the in-order successor of {@code value} (smallest key strictly greater
     * than {@code value}), or {@code null} if none exists.
     *
     * <p>Time Complexity: O(h), Space Complexity: O(1)
     *
     * @param value reference key
     * @return successor key, or {@code null}
     */
    public Integer findSuccessor(int value) {
        Node curr = root;
        Integer successor = null;
        while (curr != null) {
            if (curr.data > value) {
                successor = curr.data;
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return successor;
    }

    /**
     * Prints a rotated 90-degree ASCII representation of the BST.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void displayTree() {
        if (root == null) {
            System.out.println("  [BST is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private Node minNode(Node node) {
        Node curr = node;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr;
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

    private void postOrderRec(Node node) {
        if (node == null) {
            return;
        }
        postOrderRec(node.left);
        postOrderRec(node.right);
        System.out.print(node.data + " ");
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
     * Interactive CLI sub-menu for {@link BinarySearchTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        BinarySearchTree bst = createSampleBst();

        while (true) {
            MenuPrinter.printHeader("BINARY SEARCH TREE (com.dsa.bst)");
            bst.displayTree();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Build BST from Array");
            System.out.println("   3. Insert Node");
            System.out.println("   4. Delete Node");
            System.out.println("   5. Search Node");
            System.out.println("   6. Traversals (In / Pre / Post-Order)");
            System.out.println("   7. Find Min & Max");
            System.out.println("   8. Find Predecessor & Successor");
            System.out.println("   9. View Full BinarySearchTree.java Source");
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
                    case 2 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "buildFromArray");
                        } else if (mode == 1) {
                            bst.buildFromArray(new int[]{50, 30, 70, 20, 40, 60, 80});
                            bst.displayTree();
                        } else {
                            int[] arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                            bst.buildFromArray(arr);
                            bst.displayTree();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "insert");
                        } else if (mode == 1) {
                            BinarySearchTree demo = createSampleBst();
                            demo.insert(45);
                            demo.displayTree();
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter key to insert: ");
                            bst.insert(val);
                            bst.displayTree();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                        } else if (mode == 1) {
                            BinarySearchTree demo = createSampleBst();
                            System.out.println("  Deleting 50 (root with 2 children):");
                            demo.delete(50);
                            demo.displayTree();
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter key to delete: ");
                            System.out.println(bst.delete(val) ? "  Deleted " + val + "." : "  " + val + " not found.");
                            bst.displayTree();
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "search");
                        } else if (mode == 1) {
                            BinarySearchTree demo = createSampleBst();
                            System.out.println("  search(40) -> " + demo.search(40));
                            System.out.println("  search(99) -> " + demo.search(99));
                        } else {
                            int val = InputHelper.readInt(scanner, "Enter key to search: ");
                            System.out.println("  search(" + val + ") -> " + bst.search(val));
                        }
                    }
                    case 6 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "inOrder");
                            CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
                            CodeViewer.viewMethod(SOURCE_PATH, "postOrder");
                        } else {
                            BinarySearchTree target = (mode == 1) ? createSampleBst() : bst;
                            target.inOrder();
                            target.preOrder();
                            target.postOrder();
                        }
                    }
                    case 7 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "findMin");
                            CodeViewer.viewMethod(SOURCE_PATH, "findMax");
                        } else {
                            BinarySearchTree target = (mode == 1) ? createSampleBst() : bst;
                            System.out.println("  Min = " + target.findMin() + " | Max = " + target.findMax());
                        }
                    }
                    case 8 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "findPredecessor");
                            CodeViewer.viewMethod(SOURCE_PATH, "findSuccessor");
                        } else {
                            BinarySearchTree target = (mode == 1) ? createSampleBst() : bst;
                            int key = (mode == 1) ? 50 : InputHelper.readInt(scanner, "Enter key: ");
                            Integer pred = target.findPredecessor(key);
                            Integer succ = target.findSuccessor(key);
                            System.out.println("  Predecessor(" + key + ") = " + (pred != null ? pred : "None"));
                            System.out.println("  Successor(" + key + ")   = " + (succ != null ? succ : "None"));
                        }
                    }
                    case 9 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalStateException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Binary Search Tree");
        BinarySearchTree demo = createSampleBst();
        demo.displayTree();

        System.out.println("\nTraversals:");
        demo.inOrder();
        demo.preOrder();
        demo.postOrder();

        System.out.println("\nMin / Max & Predecessor / Successor:");
        System.out.println("  Min=" + demo.findMin() + ", Max=" + demo.findMax());
        System.out.println("  Predecessor(20)=" + demo.findPredecessor(20)
                + ", Successor(80)=" + demo.findSuccessor(80));
        System.out.println("  Predecessor(50)=" + demo.findPredecessor(50)
                + ", Successor(50)=" + demo.findSuccessor(50));

        System.out.println("\nDelete 20 (leaf), 30 (1-child after 20 gone? -> 2 children if 40 present, then 50 root):");
        demo.delete(20);
        demo.delete(50);
        demo.displayTree();
        demo.inOrder();
    }

    private static BinarySearchTree createSampleBst() {
        BinarySearchTree bst = new BinarySearchTree();
        bst.buildFromArray(new int[]{50, 30, 70, 20, 40, 60, 80});
        return bst;
    }
}

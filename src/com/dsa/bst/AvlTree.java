package com.dsa.bst;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java self-balancing AVL Tree implementation built from scratch.
 * Duplicate keys are ignored cleanly. Includes an interactive {@link #runMenu(Scanner)}
 * wired to {@link CodeViewer}.
 */
public class AvlTree {

    private static final String SOURCE_PATH = "src/com/dsa/bst/AvlTree.java";

    /**
     * AVL node storing key, subtree height, and left/right child pointers.
     */
    public static class Node {
        int data;
        int height;
        Node left;
        Node right;

        Node(int data) {
            this.data = data;
            this.height = 1;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code AvlTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public AvlTree() {
        this.root = null;
    }

    /**
     * Inserts {@code value} into the AVL tree and rebalances along the unwind path.
     * Duplicate values are ignored.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(log n) recursion stack
     *
     * @param value key to insert
     */
    public void insert(int value) {
        root = insertRec(root, value);
    }

    private Node insertRec(Node node, int value) {
        if (node == null) {
            return new Node(value);
        }
        if (value < node.data) {
            node.left = insertRec(node.left, value);
        } else if (value > node.data) {
            node.right = insertRec(node.right, value);
        } else {
            return node; // ignore duplicate
        }
        return rebalance(node);
    }

    /**
     * Deletes {@code value} from the AVL tree (handling 0, 1, and 2-child cases)
     * and rebalances along the unwind path.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(log n) recursion stack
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
            if (node.left == null || node.right == null) {
                return (node.left != null) ? node.left : node.right;
            }
            Node successor = minNode(node.right);
            node.data = successor.data;
            node.right = deleteRec(node.right, successor.data, new boolean[1]);
        }
        return rebalance(node);
    }

    /**
     * Searches for {@code value} in the AVL tree.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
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
     * Returns the stored subtree height ({@code 0} for {@code null}, {@code 1} for a leaf).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param n node to inspect
     * @return height of {@code n}
     */
    public int height(Node n) {
        return n == null ? 0 : n.height;
    }

    /**
     * Computes the balance factor {@code height(left) - height(right)}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param n node to inspect
     * @return balance factor
     */
    public int getBalanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    /**
     * Performs a single right rotation around {@code y} and updates heights in {@code O(1)}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param y unbalanced root of subtree
     * @return new subtree root
     */
    private Node rightRotate(Node y) {
        Node x = y.left;
        Node t2 = x.right;

        x.right = y;
        y.left = t2;

        y.height = 1 + Math.max(height(y.left), height(y.right));
        x.height = 1 + Math.max(height(x.left), height(x.right));
        return x;
    }

    /**
     * Performs a single left rotation around {@code x} and updates heights in {@code O(1)}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param x unbalanced root of subtree
     * @return new subtree root
     */
    private Node leftRotate(Node x) {
        Node y = x.right;
        Node t2 = y.left;

        y.left = x;
        x.right = t2;

        x.height = 1 + Math.max(height(x.left), height(x.right));
        y.height = 1 + Math.max(height(y.left), height(y.right));
        return y;
    }

    /**
     * Updates {@code node}'s height and resolves all 4 AVL imbalance cases
     * (LL, LR, RR, RL).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param node subtree root to rebalance
     * @return balanced subtree root
     */
    private Node rebalance(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
        int bf = getBalanceFactor(node);

        // LL Case
        if (bf > 1 && getBalanceFactor(node.left) >= 0) {
            return rightRotate(node);
        }
        // LR Case
        if (bf > 1 && getBalanceFactor(node.left) < 0) {
            node.left = leftRotate(node.left);
            return rightRotate(node);
        }
        // RR Case
        if (bf < -1 && getBalanceFactor(node.right) <= 0) {
            return leftRotate(node);
        }
        // RL Case
        if (bf < -1 && getBalanceFactor(node.right) > 0) {
            node.right = rightRotate(node.right);
            return leftRotate(node);
        }
        return node;
    }

    /**
     * Prints the In-Order traversal (sorted ascending).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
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
     * Prints the Pre-Order traversal.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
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
     * Prints the Post-Order traversal.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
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
     * Prints an indented ASCII tree labeling each node as {@code val (h=H, bf=BF)}
     * so AVL balance ({@code |bf| <= 1}) is visually verifiable.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     */
    public void displayWithBalances() {
        if (root == null) {
            System.out.println("  [AVL Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    /**
     * Checks whether all nodes satisfy {@code |bf| <= 1}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     *
     * @return {@code true} if valid AVL tree
     */
    public boolean isBalanced() {
        return isBalancedRec(root);
    }

    private boolean isBalancedRec(Node node) {
        if (node == null) {
            return true;
        }
        int bf = getBalanceFactor(node);
        return Math.abs(bf) <= 1 && isBalancedRec(node.left) && isBalancedRec(node.right);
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
        System.out.println("  " + "      ".repeat(level)
                + node.data + " (h=" + node.height + ", bf=" + getBalanceFactor(node) + ")");
        displayRec(node.left, level + 1);
    }

    /**
     * Interactive CLI sub-menu for {@link AvlTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        AvlTree avl = createSampleAvl();

        while (true) {
            MenuPrinter.printHeader("AVL TREE — SELF-BALANCING (com.dsa.bst)");
            avl.displayWithBalances();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Rotations & Rebalancing)");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Delete Key");
            System.out.println("   4. Search Key");
            System.out.println("   5. Traversals (In / Pre / Post-Order)");
            System.out.println("   6. Build from Array");
            System.out.println("   7. View Full AvlTree.java Source");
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
                        CodeViewer.viewMethod(SOURCE_PATH, "insert");
                        CodeViewer.viewMethod(SOURCE_PATH, "rebalance");
                    } else if (mode == 1) {
                        AvlTree demo = new AvlTree();
                        for (int k : new int[]{10, 20, 30, 40, 50, 25}) {
                            demo.insert(k);
                        }
                        demo.displayWithBalances();
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to insert: ");
                        avl.insert(val);
                        avl.displayWithBalances();
                    }
                }
                case 3 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "delete");
                    } else if (mode == 1) {
                        AvlTree demo = createSampleAvl();
                        System.out.println("  Deleting 10:");
                        demo.delete(10);
                        demo.displayWithBalances();
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to delete: ");
                        System.out.println(avl.delete(val) ? "  Deleted " + val + "." : "  " + val + " not found.");
                        avl.displayWithBalances();
                    }
                }
                case 4 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "search");
                    } else if (mode == 1) {
                        AvlTree demo = createSampleAvl();
                        System.out.println("  search(25) -> " + demo.search(25) + ", search(99) -> " + demo.search(99));
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to search: ");
                        System.out.println("  search(" + val + ") -> " + avl.search(val));
                    }
                }
                case 5 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "inOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "postOrder");
                    } else {
                        AvlTree target = (mode == 1) ? createSampleAvl() : avl;
                        target.inOrder();
                        target.preOrder();
                        target.postOrder();
                    }
                }
                case 6 -> {
                    int[] arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                    avl = new AvlTree();
                    for (int v : arr) {
                        avl.insert(v);
                    }
                    avl.displayWithBalances();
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
        MenuPrinter.printSubHeader("Full Quick Demo: AVL Tree (10, 20, 30, 40, 50, 25)");
        AvlTree demo = new AvlTree();
        for (int k : new int[]{10, 20, 30, 40, 50, 25}) {
            demo.insert(k);
        }
        demo.displayWithBalances();
        System.out.println("  isBalanced() = " + demo.isBalanced());
        demo.inOrder();

        System.out.println("\nDeleting 10 (triggers rebalancing):");
        demo.delete(10);
        demo.displayWithBalances();
        System.out.println("  isBalanced() = " + demo.isBalanced());
    }

    private static AvlTree createSampleAvl() {
        AvlTree t = new AvlTree();
        for (int k : new int[]{10, 20, 30, 40, 50, 25}) {
            t.insert(k);
        }
        return t;
    }
}

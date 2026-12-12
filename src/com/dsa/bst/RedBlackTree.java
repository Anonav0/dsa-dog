package com.dsa.bst;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Red-Black Tree implementation built from scratch using a shared
 * {@code BLACK} {@code NIL} sentinel node. Duplicate keys are ignored cleanly.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class RedBlackTree {

    private static final String SOURCE_PATH = "src/com/dsa/bst/RedBlackTree.java";

    /**
     * Node color in a Red-Black Tree.
     */
    public enum Color {
        RED,
        BLACK
    }

    /**
     * Red-Black Tree node storing key, color, and left/right/parent pointers.
     */
    public static class Node {
        int data;
        Color color;
        Node left;
        Node right;
        Node parent;

        Node(int data, Color color) {
            this.data = data;
            this.color = color;
        }
    }

    private final Node NIL;
    private Node root;

    /**
     * Constructs an empty {@code RedBlackTree} with a shared {@code BLACK} {@code NIL} sentinel.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public RedBlackTree() {
        this.NIL = new Node(0, Color.BLACK);
        this.NIL.left = this.NIL;
        this.NIL.right = this.NIL;
        this.NIL.parent = this.NIL;
        this.root = this.NIL;
    }

    /**
     * Inserts {@code value} as a {@code RED} node and calls {@link #fixInsert(Node)}
     * to restore Red-Black properties. Duplicate keys are ignored.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param value key to insert
     */
    public void insert(int value) {
        Node parent = NIL;
        Node curr = root;
        while (curr != NIL) {
            parent = curr;
            if (value < curr.data) {
                curr = curr.left;
            } else if (value > curr.data) {
                curr = curr.right;
            } else {
                return; // ignore duplicate
            }
        }

        Node z = new Node(value, Color.RED);
        z.left = NIL;
        z.right = NIL;
        z.parent = parent;

        if (parent == NIL) {
            root = z;
        } else if (value < parent.data) {
            parent.left = z;
        } else {
            parent.right = z;
        }

        fixInsert(z);
    }

    /**
     * Restores Red-Black properties after insertion (Red Uncle, Black Uncle Triangle,
     * Black Uncle Line, and ensuring {@code root.color == BLACK}).
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param z newly inserted node
     */
    private void fixInsert(Node z) {
        while (z.parent.color == Color.RED) {
            if (z.parent == z.parent.parent.left) {
                Node uncle = z.parent.parent.right;
                if (uncle.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        leftRotate(z);
                    }
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    rightRotate(z.parent.parent);
                }
            } else {
                Node uncle = z.parent.parent.left;
                if (uncle.color == Color.RED) {
                    z.parent.color = Color.BLACK;
                    uncle.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rightRotate(z);
                    }
                    z.parent.color = Color.BLACK;
                    z.parent.parent.color = Color.RED;
                    leftRotate(z.parent.parent);
                }
            }
        }
        root.color = Color.BLACK;
        NIL.parent = NIL;
        NIL.color = Color.BLACK;
    }

    /**
     * Deletes {@code value} from the Red-Black Tree using RB-transplant and calls
     * {@link #fixDelete(Node)} if a {@code BLACK} node was removed or moved.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param value key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int value) {
        Node z = findNode(value);
        if (z == NIL) {
            return false;
        }

        Node y = z;
        Color yOriginalColor = y.color;
        Node x;

        if (z.left == NIL) {
            x = z.right;
            transplant(z, z.right);
        } else if (z.right == NIL) {
            x = z.left;
            transplant(z, z.left);
        } else {
            y = minimum(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                x.parent = y;
            } else {
                transplant(y, y.right);
                y.right = z.right;
                y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            y.left.parent = y;
            y.color = z.color;
        }

        if (yOriginalColor == Color.BLACK) {
            fixDelete(x);
        }
        NIL.parent = NIL;
        NIL.color = Color.BLACK;
        return true;
    }

    /**
     * Restores Red-Black properties after deletion by resolving all 4 double-black
     * sibling cases across both left and right mirror symmetries.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param x replacement node carrying extra blackness
     */
    private void fixDelete(Node x) {
        while (x != root && x.color == Color.BLACK) {
            if (x == x.parent.left) {
                Node w = x.parent.right;
                if (w.color == Color.RED) {
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    leftRotate(x.parent);
                    w = x.parent.right;
                }
                if (w.left.color == Color.BLACK && w.right.color == Color.BLACK) {
                    w.color = Color.RED;
                    x = x.parent;
                } else {
                    if (w.right.color == Color.BLACK) {
                        w.left.color = Color.BLACK;
                        w.color = Color.RED;
                        rightRotate(w);
                        w = x.parent.right;
                    }
                    w.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    w.right.color = Color.BLACK;
                    leftRotate(x.parent);
                    x = root;
                }
            } else {
                Node w = x.parent.left;
                if (w.color == Color.RED) {
                    w.color = Color.BLACK;
                    x.parent.color = Color.RED;
                    rightRotate(x.parent);
                    w = x.parent.left;
                }
                if (w.right.color == Color.BLACK && w.left.color == Color.BLACK) {
                    w.color = Color.RED;
                    x = x.parent;
                } else {
                    if (w.left.color == Color.BLACK) {
                        w.right.color = Color.BLACK;
                        w.color = Color.RED;
                        leftRotate(w);
                        w = x.parent.left;
                    }
                    w.color = x.parent.color;
                    x.parent.color = Color.BLACK;
                    w.left.color = Color.BLACK;
                    rightRotate(x.parent);
                    x = root;
                }
            }
        }
        x.color = Color.BLACK;
    }

    /**
     * Searches for {@code value} in the Red-Black Tree.
     *
     * <p>Time Complexity: O(log n), Space Complexity: O(1)
     *
     * @param value key to find
     * @return {@code true} if present
     */
    public boolean search(int value) {
        return findNode(value) != NIL;
    }

    /**
     * Performs a left rotation around {@code x} in {@code O(1)} time.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param x pivot node
     */
    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != NIL) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == NIL) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    /**
     * Performs a right rotation around {@code y} in {@code O(1)} time.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param y pivot node
     */
    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != NIL) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == NIL) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void transplant(Node u, Node v) {
        if (u.parent == NIL) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        v.parent = u.parent;
    }

    private Node minimum(Node node) {
        Node curr = node;
        while (curr.left != NIL) {
            curr = curr.left;
        }
        return curr;
    }

    private Node findNode(int value) {
        Node curr = root;
        while (curr != NIL) {
            if (value == curr.data) {
                return curr;
            }
            curr = value < curr.data ? curr.left : curr.right;
        }
        return NIL;
    }

    /**
     * Prints the In-Order traversal (sorted ascending).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     */
    public void inOrder() {
        System.out.print("  In-Order  : ");
        if (root == NIL) {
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
        if (root == NIL) {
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
        if (root == NIL) {
            System.out.println("(empty)");
            return;
        }
        postOrderRec(root);
        System.out.println();
    }

    /**
     * Prints an indented ASCII tree labeling each node as {@code val [R]} or {@code val [B]}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     */
    public void displayWithColors() {
        if (root == NIL) {
            System.out.println("  [Red-Black Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    /**
     * Verifies all Red-Black Tree invariants (black root, no consecutive reds, uniform black-height).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     *
     * @return {@code true} if all invariants hold
     */
    public boolean verifyProperties() {
        if (root == NIL) {
            return NIL.color == Color.BLACK;
        }
        if (root.color != Color.BLACK) {
            return false;
        }
        return checkBlackHeight(root) != -1;
    }

    private int checkBlackHeight(Node node) {
        if (node == NIL) {
            return 1;
        }
        if (node.color == Color.RED && (node.left.color == Color.RED || node.right.color == Color.RED)) {
            return -1;
        }
        int leftBh = checkBlackHeight(node.left);
        int rightBh = checkBlackHeight(node.right);
        if (leftBh == -1 || rightBh == -1 || leftBh != rightBh) {
            return -1;
        }
        return leftBh + (node.color == Color.BLACK ? 1 : 0);
    }

    private void inOrderRec(Node node) {
        if (node == NIL) {
            return;
        }
        inOrderRec(node.left);
        System.out.print(node.data + " ");
        inOrderRec(node.right);
    }

    private void preOrderRec(Node node) {
        if (node == NIL) {
            return;
        }
        System.out.print(node.data + " ");
        preOrderRec(node.left);
        preOrderRec(node.right);
    }

    private void postOrderRec(Node node) {
        if (node == NIL) {
            return;
        }
        postOrderRec(node.left);
        postOrderRec(node.right);
        System.out.print(node.data + " ");
    }

    private void displayRec(Node node, int level) {
        if (node == NIL) {
            return;
        }
        displayRec(node.right, level + 1);
        String tag = node.color == Color.RED ? "[R]" : "[B]";
        System.out.println("  " + "     ".repeat(level) + node.data + " " + tag);
        displayRec(node.left, level + 1);
    }

    /**
     * Interactive CLI sub-menu for {@link RedBlackTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        RedBlackTree rbt = createSampleRbt();

        while (true) {
            MenuPrinter.printHeader("RED-BLACK TREE — SELF-BALANCING (com.dsa.bst)");
            rbt.displayWithColors();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Delete Key");
            System.out.println("   4. Search Key");
            System.out.println("   5. Traversals (In / Pre / Post-Order)");
            System.out.println("   6. Build from Array");
            System.out.println("   7. View Full RedBlackTree.java Source");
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
                        CodeViewer.viewMethod(SOURCE_PATH, "fixInsert");
                    } else if (mode == 1) {
                        RedBlackTree demo = createSampleRbt();
                        demo.displayWithColors();
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to insert: ");
                        rbt.insert(val);
                        rbt.displayWithColors();
                    }
                }
                case 3 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "delete");
                        CodeViewer.viewMethod(SOURCE_PATH, "fixDelete");
                    } else if (mode == 1) {
                        RedBlackTree demo = createSampleRbt();
                        System.out.println("  Deleting 20:");
                        demo.delete(20);
                        demo.displayWithColors();
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to delete: ");
                        System.out.println(rbt.delete(val) ? "  Deleted " + val + "." : "  " + val + " not found.");
                        rbt.displayWithColors();
                    }
                }
                case 4 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "search");
                    } else if (mode == 1) {
                        RedBlackTree demo = createSampleRbt();
                        System.out.println("  search(30) -> " + demo.search(30) + ", search(99) -> " + demo.search(99));
                    } else {
                        int val = InputHelper.readInt(scanner, "Enter key to search: ");
                        System.out.println("  search(" + val + ") -> " + rbt.search(val));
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
                        RedBlackTree target = (mode == 1) ? createSampleRbt() : rbt;
                        target.inOrder();
                        target.preOrder();
                        target.postOrder();
                    }
                }
                case 6 -> {
                    int[] arr = InputHelper.readIntArray(scanner, "Enter space-separated integers: ");
                    rbt = new RedBlackTree();
                    for (int v : arr) {
                        rbt.insert(v);
                    }
                    rbt.displayWithColors();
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
        MenuPrinter.printSubHeader("Full Quick Demo: Red-Black Tree (10, 20, 30, 15, 25, 5, 1)");
        RedBlackTree demo = createSampleRbt();
        demo.displayWithColors();
        System.out.println("  verifyProperties() = " + demo.verifyProperties());
        demo.inOrder();

        System.out.println("\nDeleting 20 (triggers RB transplant + fixDelete):");
        demo.delete(20);
        demo.displayWithColors();
        System.out.println("  verifyProperties() = " + demo.verifyProperties());
    }

    private static RedBlackTree createSampleRbt() {
        RedBlackTree t = new RedBlackTree();
        for (int k : new int[]{10, 20, 30, 15, 25, 5, 1}) {
            t.insert(k);
        }
        return t;
    }
}

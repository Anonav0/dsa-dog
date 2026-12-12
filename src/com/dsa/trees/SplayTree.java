package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java self-adjusting Splay Tree implementation built from scratch using
 * bottom-up {@code parent}-pointer splaying with explicit Zig, Zig-Zig, and Zig-Zag steps.
 * Duplicate keys are ignored cleanly. Includes {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class SplayTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/SplayTree.java";

    private static class Node {
        final int key;
        Node left;
        Node right;
        Node parent;

        Node(int key) {
            this.key = key;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code SplayTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public SplayTree() {
        this.root = null;
    }

    /**
     * Moves node {@code x} to the root using Zig (single rotation), Zig-Zig
     * (same-side double rotation), and Zig-Zag (opposite-side double rotation) steps.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(1)
     *
     * @param x node to splay to the root
     */
    private void splay(Node x) {
        if (x == null) {
            return;
        }
        while (x.parent != null) {
            Node p = x.parent;
            Node g = p.parent;
            if (g == null) {
                // Zig step
                if (x == p.left) {
                    rightRotate(p);
                } else {
                    leftRotate(p);
                }
            } else if (x == p.left && p == g.left) {
                // Zig-Zig (Left-Left)
                rightRotate(g);
                rightRotate(p);
            } else if (x == p.right && p == g.right) {
                // Zig-Zig (Right-Right)
                leftRotate(g);
                leftRotate(p);
            } else if (x == p.right && p == g.left) {
                // Zig-Zag (Left-Right)
                leftRotate(p);
                rightRotate(g);
            } else {
                // Zig-Zag (Right-Left)
                rightRotate(p);
                leftRotate(g);
            }
        }
        root = x;
    }

    /**
     * Inserts {@code key} and splays the new (or existing) node to the root.
     * Duplicate keys are ignored after splaying.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(1)
     *
     * @param key integer key to insert
     */
    public void insert(int key) {
        if (root == null) {
            root = new Node(key);
            return;
        }
        Node curr = root;
        Node parent = null;
        while (curr != null) {
            parent = curr;
            if (key < curr.key) {
                curr = curr.left;
            } else if (key > curr.key) {
                curr = curr.right;
            } else {
                splay(curr); // duplicate: splay existing and return
                return;
            }
        }
        Node newNode = new Node(key);
        newNode.parent = parent;
        if (key < parent.key) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        splay(newNode);
    }

    /**
     * Searches for {@code key} and splays either the found node or the last visited
     * node to the root.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(1)
     *
     * @param key integer key to search
     * @return {@code true} if {@code key} is present
     */
    public boolean search(int key) {
        if (root == null) {
            return false;
        }
        Node curr = root;
        Node lastVisited = root;
        while (curr != null) {
            lastVisited = curr;
            if (key == curr.key) {
                splay(curr);
                return true;
            }
            curr = (key < curr.key) ? curr.left : curr.right;
        }
        splay(lastVisited);
        return false;
    }

    /**
     * Deletes {@code key} from the Splay Tree: splays {@code key} to root, removes it,
     * splays the maximum of the left subtree to the new root, and attaches the right subtree.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(1)
     *
     * @param key integer key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int key) {
        if (!search(key)) {
            return false;
        }
        Node leftSub = root.left;
        Node rightSub = root.right;
        if (leftSub == null) {
            root = rightSub;
            if (root != null) {
                root.parent = null;
            }
            return true;
        }

        leftSub.parent = null;
        root = leftSub;
        Node maxLeft = leftSub;
        while (maxLeft.right != null) {
            maxLeft = maxLeft.right;
        }
        splay(maxLeft);
        root.right = rightSub;
        if (rightSub != null) {
            rightSub.parent = root;
        }
        return true;
    }

    /**
     * Prints the In-Order traversal (sorted ascending).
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
     * Prints the Pre-Order traversal (root appears first, showing splay effect).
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
     * Prints an indented ASCII representation of the Splay Tree.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void displayTree() {
        if (root == null) {
            System.out.println("  [Splay Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private void leftRotate(Node x) {
        Node y = x.right;
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    private void rightRotate(Node y) {
        Node x = y.left;
        y.left = x.right;
        if (x.right != null) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.left) {
            y.parent.left = x;
        } else {
            y.parent.right = x;
        }
        x.right = y;
        y.parent = x;
    }

    private void inOrderRec(Node node) {
        if (node == null) {
            return;
        }
        inOrderRec(node.left);
        System.out.print(node.key + " ");
        inOrderRec(node.right);
    }

    private void preOrderRec(Node node) {
        if (node == null) {
            return;
        }
        System.out.print(node.key + " ");
        preOrderRec(node.left);
        preOrderRec(node.right);
    }

    private void displayRec(Node node, int level) {
        if (node == null) {
            return;
        }
        displayRec(node.right, level + 1);
        System.out.println("  " + "    ".repeat(level) + node.key);
        displayRec(node.left, level + 1);
    }

    /**
     * Interactive CLI sub-menu for {@link SplayTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        SplayTree splay = createSampleSplay();

        while (true) {
            MenuPrinter.printHeader("SPLAY TREE — SELF-ADJUSTING (com.dsa.trees)");
            splay.displayTree();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Watch Leaf Splay to Root)");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Search Key (Splays to Root)");
            System.out.println("   4. Delete Key");
            System.out.println("   5. Traversals (In-Order & Pre-Order)");
            System.out.println("   6. View Full SplayTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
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
                        CodeViewer.viewMethod(SOURCE_PATH, "splay");
                    } else if (mode == 1) {
                        createSampleSplay().displayTree();
                    } else {
                        splay.insert(InputHelper.readInt(scanner, "Enter key to insert: "));
                        splay.displayTree();
                    }
                }
                case 3 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "search");
                    } else if (mode == 1) {
                        SplayTree demo = createSampleSplay();
                        System.out.println("  Before search(10):");
                        demo.displayTree();
                        System.out.println("  search(10) -> " + demo.search(10) + " (10 is now root):");
                        demo.displayTree();
                    } else {
                        int k = InputHelper.readInt(scanner, "Enter key to search: ");
                        System.out.println("  search(" + k + ") -> " + splay.search(k));
                        splay.displayTree();
                    }
                }
                case 4 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "delete");
                    } else if (mode == 1) {
                        SplayTree demo = createSampleSplay();
                        demo.delete(30);
                        demo.displayTree();
                    } else {
                        int k = InputHelper.readInt(scanner, "Enter key to delete: ");
                        System.out.println(splay.delete(k) ? "  Deleted " + k + "." : "  " + k + " not found.");
                        splay.displayTree();
                    }
                }
                case 5 -> {
                    int mode = InputHelper.askMode(scanner);
                    if (mode == 0) {
                        shouldPause = false;
                    } else if (mode == 3) {
                        CodeViewer.viewMethod(SOURCE_PATH, "inOrder");
                        CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
                    } else {
                        splay.inOrder();
                        splay.preOrder();
                    }
                }
                case 6 -> CodeViewer.viewFile(SOURCE_PATH);
                default -> System.out.println("  [!] Unknown option.");
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Splay Tree (10, 20, 30, 40, 50)");
        SplayTree demo = createSampleSplay();
        System.out.println("After inserting 10..50 (50 is root):");
        demo.displayTree();

        System.out.println("\nSearching deep leaf 10 -> splays 10 to root:");
        demo.search(10);
        demo.displayTree();
        demo.preOrder();
        demo.inOrder();

        System.out.println("\nDeleting 30:");
        demo.delete(30);
        demo.displayTree();
    }

    private static SplayTree createSampleSplay() {
        SplayTree t = new SplayTree();
        for (int k : new int[]{10, 20, 30, 40, 50}) {
            t.insert(k);
        }
        return t;
    }
}

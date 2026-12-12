package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java general Binary Tree implementation built from scratch without
 * {@code java.util} collections. Uses level-order (BFS) insertion and deepest-node
 * replacement for deletion, and includes an interactive {@link #runMenu(Scanner)}
 * wired to {@link CodeViewer}.
 */
public class BinaryTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/BinaryTree.java";

    /**
     * Binary tree node storing an integer payload and left/right child pointers.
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
    private int size;

    /**
     * Constructs an empty {@code BinaryTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public BinaryTree() {
        this.root = null;
        this.size = 0;
    }

    /**
     * Inserts {@code value} at the first available position in level-order (BFS)
     * so the tree remains compact.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param value integer to insert
     */
    public void insert(int value) {
        Node newNode = new Node(value);
        if (root == null) {
            root = newNode;
            size = 1;
            return;
        }

        Node[] queue = new Node[size + 1];
        int front = 0;
        int rear = 0;
        queue[rear++] = root;

        while (front < rear) {
            Node curr = queue[front++];
            if (curr.left == null) {
                curr.left = newNode;
                size++;
                return;
            }
            queue[rear++] = curr.left;

            if (curr.right == null) {
                curr.right = newNode;
                size++;
                return;
            }
            queue[rear++] = curr.right;
        }
    }

    /**
     * Deletes the first node matching {@code value} by replacing its data with the
     * deepest rightmost node's data and removing the deepest node.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     *
     * @param value integer to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int value) {
        if (root == null) {
            return false;
        }
        if (root.left == null && root.right == null) {
            if (root.data == value) {
                root = null;
                size = 0;
                return true;
            }
            return false;
        }

        Node[] queue = new Node[size];
        Node[] parents = new Node[size];
        int front = 0;
        int rear = 0;
        queue[rear] = root;
        parents[rear] = null;
        rear++;

        Node targetNode = null;
        Node deepestNode = null;
        Node deepestParent = null;

        while (front < rear) {
            deepestNode = queue[front];
            deepestParent = parents[front];
            front++;

            if (targetNode == null && deepestNode.data == value) {
                targetNode = deepestNode;
            }
            if (deepestNode.left != null) {
                queue[rear] = deepestNode.left;
                parents[rear] = deepestNode;
                rear++;
            }
            if (deepestNode.right != null) {
                queue[rear] = deepestNode.right;
                parents[rear] = deepestNode;
                rear++;
            }
        }

        if (targetNode == null) {
            return false;
        }

        targetNode.data = deepestNode.data;
        if (deepestParent.right == deepestNode) {
            deepestParent.right = null;
        } else {
            deepestParent.left = null;
        }
        size--;
        return true;
    }

    /**
     * Returns the height of the tree in edges ({@code -1} if empty, {@code 0} for a single root).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h) recursion stack
     *
     * @return height in edges
     */
    public int heightOfTree() {
        return heightHelper(root);
    }

    /**
     * Returns the subtree height (in edges) of the first node matching {@code value},
     * or {@code -1} if {@code value} is not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     *
     * @param value target node value
     * @return subtree height in edges, or {@code -1} if absent
     */
    public int heightOfNode(int value) {
        Node target = findNode(root, value);
        return target == null ? -1 : heightHelper(target);
    }

    /**
     * Returns the depth (edges from {@code root}) of the first node matching {@code value},
     * or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     *
     * @param value target node value
     * @return depth in edges ({@code 0} for root), or {@code -1} if absent
     */
    public int depthOfNode(int value) {
        return depthHelper(root, value, 0);
    }

    /**
     * Returns the degree (number of direct non-null children: {@code 0, 1, or 2})
     * of the first node matching {@code value}, or {@code -1} if not found.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     *
     * @param value target node value
     * @return degree ({@code 0..2}), or {@code -1} if absent
     */
    public int degreeOfNode(int value) {
        Node target = findNode(root, value);
        if (target == null) {
            return -1;
        }
        int deg = 0;
        if (target.left != null) {
            deg++;
        }
        if (target.right != null) {
            deg++;
        }
        return deg;
    }

    /**
     * Prints the In-Order traversal (Left -> Root -> Right).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void inOrder() {
        System.out.print("  In-Order   : ");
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
        System.out.print("  Pre-Order  : ");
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
        System.out.print("  Post-Order : ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        postOrderRec(root);
        System.out.println();
    }

    /**
     * Prints the Level-Order (Breadth-First) traversal.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     */
    public void levelOrder() {
        System.out.print("  Level-Order: ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        Node[] queue = new Node[size];
        int front = 0;
        int rear = 0;
        queue[rear++] = root;
        while (front < rear) {
            Node curr = queue[front++];
            System.out.print(curr.data + " ");
            if (curr.left != null) {
                queue[rear++] = curr.left;
            }
            if (curr.right != null) {
                queue[rear++] = curr.right;
            }
        }
        System.out.println();
    }

    /**
     * Prints a rotated 90-degree ASCII representation of the tree (right subtree on top).
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void displayTree() {
        if (root == null) {
            System.out.println("  [Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private int heightHelper(Node node) {
        if (node == null) {
            return -1;
        }
        return 1 + Math.max(heightHelper(node.left), heightHelper(node.right));
    }

    private int depthHelper(Node node, int value, int depth) {
        if (node == null) {
            return -1;
        }
        if (node.data == value) {
            return depth;
        }
        int leftDepth = depthHelper(node.left, value, depth + 1);
        if (leftDepth != -1) {
            return leftDepth;
        }
        return depthHelper(node.right, value, depth + 1);
    }

    private Node findNode(Node node, int value) {
        if (node == null) {
            return null;
        }
        if (node.data == value) {
            return node;
        }
        Node leftFound = findNode(node.left, value);
        return leftFound != null ? leftFound : findNode(node.right, value);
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
     * Interactive CLI sub-menu for {@link BinaryTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        BinaryTree tree = createSampleTree();

        while (true) {
            MenuPrinter.printHeader("BINARY TREE (com.dsa.trees)");
            tree.displayTree();
            System.out.println("  Height of Tree: " + tree.heightOfTree());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Insert Node (Level-Order)");
            System.out.println("   3. Delete Node (Deepest Replacement)");
            System.out.println("   4. Node & Tree Properties (Height / Depth / Degree)");
            System.out.println("   5. Traversals (In / Pre / Post / Level-Order)");
            System.out.println("   6. View Full BinaryTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            switch (choice) {
                case 1 -> runFullQuickDemo();
                case 2 -> shouldPause = handleInsert(scanner, tree);
                case 3 -> shouldPause = handleDelete(scanner, tree);
                case 4 -> shouldPause = handleProperties(scanner, tree);
                case 5 -> shouldPause = handleTraversals(scanner, tree);
                case 6 -> CodeViewer.viewFile(SOURCE_PATH);
                default -> System.out.println("  [!] Unknown option.");
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static boolean handleInsert(Scanner scanner, BinaryTree tree) {
        MenuPrinter.printSubHeader("Insert Node");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "insert");
            return true;
        }
        if (mode == 1) {
            BinaryTree demo = createSampleTree();
            System.out.println("  Before insert(80):");
            demo.displayTree();
            demo.insert(80);
            System.out.println("  After insert(80):");
            demo.displayTree();
            return true;
        }
        int val = InputHelper.readInt(scanner, "Enter integer to insert: ");
        tree.insert(val);
        tree.displayTree();
        return true;
    }

    private static boolean handleDelete(Scanner scanner, BinaryTree tree) {
        MenuPrinter.printSubHeader("Delete Node");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "delete");
            return true;
        }
        if (mode == 1) {
            BinaryTree demo = createSampleTree();
            System.out.println("  Before delete(20):");
            demo.displayTree();
            System.out.println("  delete(20) -> " + demo.delete(20));
            demo.displayTree();
            return true;
        }
        int val = InputHelper.readInt(scanner, "Enter value to delete: ");
        System.out.println(tree.delete(val) ? "  Deleted " + val + "." : "  Value " + val + " not found.");
        tree.displayTree();
        return true;
    }

    private static boolean handleProperties(Scanner scanner, BinaryTree tree) {
        MenuPrinter.printSubHeader("Node & Tree Properties");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "heightOfTree");
            CodeViewer.viewMethod(SOURCE_PATH, "heightOfNode");
            CodeViewer.viewMethod(SOURCE_PATH, "depthOfNode");
            CodeViewer.viewMethod(SOURCE_PATH, "degreeOfNode");
            return true;
        }
        BinaryTree target = (mode == 1) ? createSampleTree() : tree;
        int val = (mode == 1) ? 20 : InputHelper.readInt(scanner, "Enter node value to inspect: ");
        target.displayTree();
        System.out.println("  heightOfTree()        = " + target.heightOfTree());
        System.out.println("  heightOfNode(" + val + ") = " + target.heightOfNode(val));
        System.out.println("  depthOfNode(" + val + ")  = " + target.depthOfNode(val));
        System.out.println("  degreeOfNode(" + val + ") = " + target.degreeOfNode(val));
        return true;
    }

    private static boolean handleTraversals(Scanner scanner, BinaryTree tree) {
        MenuPrinter.printSubHeader("Binary Tree Traversals");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "inOrder");
            CodeViewer.viewMethod(SOURCE_PATH, "preOrder");
            CodeViewer.viewMethod(SOURCE_PATH, "postOrder");
            CodeViewer.viewMethod(SOURCE_PATH, "levelOrder");
            return true;
        }
        BinaryTree target = (mode == 1) ? createSampleTree() : tree;
        target.displayTree();
        target.inOrder();
        target.preOrder();
        target.postOrder();
        target.levelOrder();
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Binary Tree");
        BinaryTree demo = createSampleTree();
        demo.displayTree();

        System.out.println("\nTraversals:");
        demo.inOrder();
        demo.preOrder();
        demo.postOrder();
        demo.levelOrder();

        System.out.println("\nProperties (node 20 & missing 999):");
        System.out.println("  heightOfTree()    = " + demo.heightOfTree());
        System.out.println("  heightOfNode(20)  = " + demo.heightOfNode(20));
        System.out.println("  depthOfNode(20)   = " + demo.depthOfNode(20));
        System.out.println("  degreeOfNode(20)  = " + demo.degreeOfNode(20));
        System.out.println("  heightOfNode(999) = " + demo.heightOfNode(999));

        System.out.println("\nDelete 20 (replaced with deepest rightmost node):");
        demo.delete(20);
        demo.displayTree();
        demo.levelOrder();
    }

    private static BinaryTree createSampleTree() {
        BinaryTree t = new BinaryTree();
        for (int v : new int[]{10, 20, 30, 40, 50, 60, 70}) {
            t.insert(v);
        }
        return t;
    }
}

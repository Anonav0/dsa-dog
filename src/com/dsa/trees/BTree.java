package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java CLRS-style B-Tree implementation of configurable minimum degree {@code t >= 2}.
 * Supports proactive top-down splitting on insert, full 3-case CLRS deletion,
 * sorted traversal, level-by-level display, and {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class BTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/BTree.java";

    /**
     * B-Tree node holding up to {@code 2t - 1} keys and {@code 2t} child pointers.
     */
    private static class BTreeNode {
        final int[] keys;
        final BTreeNode[] children;
        int n;
        boolean leaf;

        BTreeNode(int t, boolean leaf) {
            this.keys = new int[2 * t - 1];
            this.children = new BTreeNode[2 * t];
            this.n = 0;
            this.leaf = leaf;
        }
    }

    private BTreeNode root;
    private final int t;

    /**
     * Constructs an empty B-Tree with minimum degree {@code t} ({@code t >= 2}).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param t minimum degree (each non-root node has {@code [t - 1, 2t - 1]} keys)
     * @throws IllegalArgumentException if {@code t < 2}
     */
    public BTree(int t) {
        if (t < 2) {
            throw new IllegalArgumentException("B-Tree minimum degree t must be >= 2: " + t);
        }
        this.t = t;
        this.root = null;
    }

    /**
     * Searches for {@code key} in the B-Tree.
     *
     * <p>Time Complexity: O(t log_t n), Space Complexity: O(log_t n) recursion stack
     *
     * @param key integer key to search
     * @return {@code true} if present
     */
    public boolean search(int key) {
        return root != null && searchRec(root, key);
    }

    private boolean searchRec(BTreeNode node, int key) {
        int i = 0;
        while (i < node.n && key > node.keys[i]) {
            i++;
        }
        if (i < node.n && node.keys[i] == key) {
            return true;
        }
        if (node.leaf) {
            return false;
        }
        return searchRec(node.children[i], key);
    }

    /**
     * Inserts {@code key} using proactive top-down splitting. Duplicate keys are ignored.
     *
     * <p>Time Complexity: O(t log_t n), Space Complexity: O(log_t n)
     *
     * @param key integer key to insert
     */
    public void insert(int key) {
        if (search(key)) {
            return;
        }
        if (root == null) {
            root = new BTreeNode(t, true);
            root.keys[0] = key;
            root.n = 1;
            return;
        }
        if (root.n == 2 * t - 1) {
            BTreeNode newRoot = new BTreeNode(t, false);
            newRoot.children[0] = root;
            splitChild(newRoot, 0, root);
            int i = (newRoot.keys[0] < key) ? 1 : 0;
            insertNonFull(newRoot.children[i], key);
            root = newRoot;
        } else {
            insertNonFull(root, key);
        }
    }

    private void splitChild(BTreeNode parent, int idx, BTreeNode fullChild) {
        BTreeNode rightChild = new BTreeNode(t, fullChild.leaf);
        rightChild.n = t - 1;

        for (int j = 0; j < t - 1; j++) {
            rightChild.keys[j] = fullChild.keys[j + t];
        }
        if (!fullChild.leaf) {
            for (int j = 0; j < t; j++) {
                rightChild.children[j] = fullChild.children[j + t];
            }
        }
        fullChild.n = t - 1;

        for (int j = parent.n; j >= idx + 1; j--) {
            parent.children[j + 1] = parent.children[j];
        }
        parent.children[idx + 1] = rightChild;

        for (int j = parent.n - 1; j >= idx; j--) {
            parent.keys[j + 1] = parent.keys[j];
        }
        parent.keys[idx] = fullChild.keys[t - 1];
        parent.n++;
    }

    private void insertNonFull(BTreeNode node, int key) {
        int i = node.n - 1;
        if (node.leaf) {
            while (i >= 0 && node.keys[i] > key) {
                node.keys[i + 1] = node.keys[i];
                i--;
            }
            node.keys[i + 1] = key;
            node.n++;
        } else {
            while (i >= 0 && node.keys[i] > key) {
                i--;
            }
            i++;
            if (node.children[i].n == 2 * t - 1) {
                splitChild(node, i, node.children[i]);
                if (key > node.keys[i]) {
                    i++;
                }
            }
            insertNonFull(node.children[i], key);
        }
    }

    /**
     * Deletes {@code key} using complete CLRS B-Tree deletion (leaf removal,
     * internal predecessor/successor/merge, and proactive child filling).
     *
     * <p>Time Complexity: O(t log_t n), Space Complexity: O(log_t n)
     *
     * @param key integer key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int key) {
        if (root == null || !search(key)) {
            return false;
        }
        removeRec(root, key);
        if (root.n == 0) {
            root = root.leaf ? null : root.children[0];
        }
        return true;
    }

    private void removeRec(BTreeNode node, int key) {
        int idx = 0;
        while (idx < node.n && node.keys[idx] < key) {
            idx++;
        }

        if (idx < node.n && node.keys[idx] == key) {
            if (node.leaf) {
                removeFromLeaf(node, idx);
            } else {
                removeFromInternal(node, idx);
            }
        } else {
            if (node.leaf) {
                return;
            }
            boolean isLastChild = (idx == node.n);
            if (node.children[idx].n < t) {
                fill(node, idx);
            }
            if (isLastChild && idx > node.n) {
                removeRec(node.children[idx - 1], key);
            } else {
                removeRec(node.children[idx], key);
            }
        }
    }

    private void removeFromLeaf(BTreeNode node, int idx) {
        for (int i = idx + 1; i < node.n; i++) {
            node.keys[i - 1] = node.keys[i];
        }
        node.n--;
    }

    private void removeFromInternal(BTreeNode node, int idx) {
        int key = node.keys[idx];
        if (node.children[idx].n >= t) {
            int pred = getPredecessor(node, idx);
            node.keys[idx] = pred;
            removeRec(node.children[idx], pred);
        } else if (node.children[idx + 1].n >= t) {
            int succ = getSuccessor(node, idx);
            node.keys[idx] = succ;
            removeRec(node.children[idx + 1], succ);
        } else {
            merge(node, idx);
            removeRec(node.children[idx], key);
        }
    }

    private int getPredecessor(BTreeNode node, int idx) {
        BTreeNode curr = node.children[idx];
        while (!curr.leaf) {
            curr = curr.children[curr.n];
        }
        return curr.keys[curr.n - 1];
    }

    private int getSuccessor(BTreeNode node, int idx) {
        BTreeNode curr = node.children[idx + 1];
        while (!curr.leaf) {
            curr = curr.children[0];
        }
        return curr.keys[0];
    }

    private void fill(BTreeNode node, int idx) {
        if (idx != 0 && node.children[idx - 1].n >= t) {
            borrowFromPrev(node, idx);
        } else if (idx != node.n && node.children[idx + 1].n >= t) {
            borrowFromNext(node, idx);
        } else {
            if (idx != node.n) {
                merge(node, idx);
            } else {
                merge(node, idx - 1);
            }
        }
    }

    private void borrowFromPrev(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx - 1];

        for (int i = child.n - 1; i >= 0; i--) {
            child.keys[i + 1] = child.keys[i];
        }
        if (!child.leaf) {
            for (int i = child.n; i >= 0; i--) {
                child.children[i + 1] = child.children[i];
            }
        }
        child.keys[0] = node.keys[idx - 1];
        if (!child.leaf) {
            child.children[0] = sibling.children[sibling.n];
        }
        node.keys[idx - 1] = sibling.keys[sibling.n - 1];
        child.n++;
        sibling.n--;
    }

    private void borrowFromNext(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        child.keys[child.n] = node.keys[idx];
        if (!child.leaf) {
            child.children[child.n + 1] = sibling.children[0];
        }
        node.keys[idx] = sibling.keys[0];

        for (int i = 1; i < sibling.n; i++) {
            sibling.keys[i - 1] = sibling.keys[i];
        }
        if (!sibling.leaf) {
            for (int i = 1; i <= sibling.n; i++) {
                sibling.children[i - 1] = sibling.children[i];
            }
        }
        child.n++;
        sibling.n--;
    }

    private void merge(BTreeNode node, int idx) {
        BTreeNode child = node.children[idx];
        BTreeNode sibling = node.children[idx + 1];

        child.keys[t - 1] = node.keys[idx];
        for (int i = 0; i < sibling.n; i++) {
            child.keys[i + t] = sibling.keys[i];
        }
        if (!child.leaf) {
            for (int i = 0; i <= sibling.n; i++) {
                child.children[i + t] = sibling.children[i];
            }
        }
        for (int i = idx + 1; i < node.n; i++) {
            node.keys[i - 1] = node.keys[i];
        }
        for (int i = idx + 2; i <= node.n; i++) {
            node.children[i - 1] = node.children[i];
        }
        child.n += sibling.n + 1;
        node.n--;
    }

    /**
     * Prints all keys in sorted ascending order.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log_t n)
     */
    public void traverse() {
        System.out.print("  Sorted Keys: ");
        if (root == null) {
            System.out.println("(empty)");
            return;
        }
        traverseRec(root);
        System.out.println();
    }

    private void traverseRec(BTreeNode node) {
        int i;
        for (i = 0; i < node.n; i++) {
            if (!node.leaf) {
                traverseRec(node.children[i]);
            }
            System.out.print(node.keys[i] + " ");
        }
        if (!node.leaf) {
            traverseRec(node.children[i]);
        }
    }

    /**
     * Prints the B-Tree level by level as {@code [k1, k2] | [k3, k4]}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     */
    public void displayByLevel() {
        if (root == null) {
            System.out.println("  [B-Tree is empty]");
            return;
        }
        Queue<BTreeNode> queue = new LinkedList<>();
        queue.offer(root);
        int level = 0;
        while (!queue.isEmpty()) {
            int count = queue.size();
            StringBuilder sb = new StringBuilder("  Level ").append(level++).append(": ");
            for (int c = 0; c < count; c++) {
                BTreeNode curr = queue.poll();
                if (c > 0) {
                    sb.append(" | ");
                }
                sb.append("[");
                for (int i = 0; i < curr.n; i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(curr.keys[i]);
                }
                sb.append("]");
                if (!curr.leaf) {
                    for (int i = 0; i <= curr.n; i++) {
                        queue.offer(curr.children[i]);
                    }
                }
            }
            System.out.println(sb);
        }
    }

    /**
     * Interactive CLI sub-menu for {@link BTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        BTree btree = createSampleBTree();

        while (true) {
            MenuPrinter.printHeader("B-TREE (t=" + btree.t + ", com.dsa.trees)");
            btree.displayByLevel();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Splits, Borrow & Merge)");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Delete Key");
            System.out.println("   4. Search Key");
            System.out.println("   5. Sorted Traverse");
            System.out.println("   6. Create New B-Tree (Custom Degree t >= 2)");
            System.out.println("   7. View Full BTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 7);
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
                            CodeViewer.viewMethod(SOURCE_PATH, "insert");
                            CodeViewer.viewMethod(SOURCE_PATH, "splitChild");
                        } else if (mode == 1) {
                            BTree demo = createSampleBTree();
                            demo.displayByLevel();
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to insert: ");
                            btree.insert(k);
                            btree.displayByLevel();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                            CodeViewer.viewMethod(SOURCE_PATH, "fill");
                        } else if (mode == 1) {
                            BTree demo = createSampleBTree();
                            demo.delete(6);
                            demo.delete(13);
                            demo.displayByLevel();
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to delete: ");
                            System.out.println(btree.delete(k) ? "  Deleted " + k + "." : "  " + k + " not found.");
                            btree.displayByLevel();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "search");
                        } else if (mode == 1) {
                            BTree demo = createSampleBTree();
                            System.out.println("  search(12) -> " + demo.search(12) + ", search(99) -> " + demo.search(99));
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to search: ");
                            System.out.println("  search(" + k + ") -> " + btree.search(k));
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "traverse");
                        } else {
                            btree.traverse();
                        }
                    }
                    case 6 -> {
                        int deg = InputHelper.readInt(scanner, "Enter minimum degree t (>= 2): ");
                        btree = new BTree(deg);
                        System.out.println("  Created empty B-Tree with t = " + deg + ".");
                    }
                    case 7 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: B-Tree (t = 3)");
        BTree demo = createSampleBTree();
        demo.displayByLevel();
        demo.traverse();

        System.out.println("\nDeleting 6 and 13 (triggers borrow/merge):");
        demo.delete(6);
        demo.delete(13);
        demo.displayByLevel();
        demo.traverse();
    }

    private static BTree createSampleBTree() {
        BTree t3 = new BTree(3);
        for (int k : new int[]{1, 3, 7, 10, 11, 13, 14, 15, 18, 16, 19, 24, 25, 26, 21, 4, 5, 20, 22, 2, 17, 12, 6}) {
            t3.insert(k);
        }
        return t3;
    }
}

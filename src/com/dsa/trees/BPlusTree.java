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
 * Pure-Java B+ Tree implementation of configurable order {@code m >= 3}.
 * Internal nodes store routing keys only; leaf nodes store all keys and are
 * linked via {@code nextLeaf} for fast range queries. Includes {@link #runMenu(Scanner)}
 * wired to {@link CodeViewer}.
 */
public class BPlusTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/BPlusTree.java";

    private abstract static class Node {
        final int[] keys;
        int keyCount;

        Node(int maxKeys) {
            this.keys = new int[maxKeys + 1]; // +1 buffer before split
            this.keyCount = 0;
        }

        abstract boolean isLeaf();
    }

    private static class InternalNode extends Node {
        final Node[] children;

        InternalNode(int order) {
            super(order - 1);
            this.children = new Node[order + 1]; // +1 buffer before split
        }

        @Override
        boolean isLeaf() {
            return false;
        }
    }

    private static class LeafNode extends Node {
        LeafNode nextLeaf;

        LeafNode(int order) {
            super(order - 1);
        }

        @Override
        boolean isLeaf() {
            return true;
        }
    }

    private record SplitResult(int promotedKey, Node rightChild) {
    }

    private final int order;
    private final int maxKeys;
    private final int minKeys;
    private Node root;

    /**
     * Constructs an empty B+ Tree of order {@code order} ({@code order >= 3}).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param order maximum children per internal node (must be {@code >= 3})
     * @throws IllegalArgumentException if {@code order < 3}
     */
    public BPlusTree(int order) {
        if (order < 3) {
            throw new IllegalArgumentException("B+ Tree order must be >= 3: " + order);
        }
        this.order = order;
        this.maxKeys = order - 1;
        this.minKeys = (order - 1) / 2;
        this.root = null;
    }

    /**
     * Routes down internal nodes to the target leaf and checks if {@code key} exists.
     *
     * <p>Time Complexity: O(log_m n), Space Complexity: O(1)
     *
     * @param key integer key to search
     * @return {@code true} if present
     */
    public boolean search(int key) {
        if (root == null) {
            return false;
        }
        LeafNode leaf = findLeaf(key);
        for (int i = 0; i < leaf.keyCount; i++) {
            if (leaf.keys[i] == key) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inserts {@code key} into the appropriate leaf, splitting overflowing leaves
     * (copying first key of right leaf up) and overflowing internal nodes (pushing
     * middle key up). Duplicate keys are ignored.
     *
     * <p>Time Complexity: O(log_m n), Space Complexity: O(log_m n) recursion stack
     *
     * @param key integer key to insert
     */
    public void insert(int key) {
        if (root == null) {
            LeafNode leaf = new LeafNode(order);
            leaf.keys[0] = key;
            leaf.keyCount = 1;
            root = leaf;
            return;
        }
        if (search(key)) {
            return;
        }

        SplitResult split = insertRec(root, key);
        if (split != null) {
            InternalNode newRoot = new InternalNode(order);
            newRoot.keys[0] = split.promotedKey();
            newRoot.children[0] = root;
            newRoot.children[1] = split.rightChild();
            newRoot.keyCount = 1;
            root = newRoot;
        }
    }

    private SplitResult insertRec(Node node, int key) {
        if (node.isLeaf()) {
            LeafNode leaf = (LeafNode) node;
            insertIntoLeaf(leaf, key);
            if (leaf.keyCount <= maxKeys) {
                return null;
            }
            return splitLeaf(leaf);
        }

        InternalNode internal = (InternalNode) node;
        int childIdx = 0;
        while (childIdx < internal.keyCount && key >= internal.keys[childIdx]) {
            childIdx++;
        }

        SplitResult childSplit = insertRec(internal.children[childIdx], key);
        if (childSplit == null) {
            return null;
        }

        insertIntoInternal(internal, childIdx, childSplit.promotedKey(), childSplit.rightChild());
        if (internal.keyCount <= maxKeys) {
            return null;
        }
        return splitInternal(internal);
    }

    private void insertIntoLeaf(LeafNode leaf, int key) {
        int i = leaf.keyCount - 1;
        while (i >= 0 && leaf.keys[i] > key) {
            leaf.keys[i + 1] = leaf.keys[i];
            i--;
        }
        leaf.keys[i + 1] = key;
        leaf.keyCount++;
    }

    private SplitResult splitLeaf(LeafNode leaf) {
        int mid = leaf.keyCount / 2;
        LeafNode right = new LeafNode(order);

        int write = 0;
        for (int i = mid; i < leaf.keyCount; i++) {
            right.keys[write++] = leaf.keys[i];
        }
        right.keyCount = write;
        leaf.keyCount = mid;

        right.nextLeaf = leaf.nextLeaf;
        leaf.nextLeaf = right;

        return new SplitResult(right.keys[0], right);
    }

    private void insertIntoInternal(InternalNode internal, int keyIdx, int key, Node rightChild) {
        for (int i = internal.keyCount - 1; i >= keyIdx; i--) {
            internal.keys[i + 1] = internal.keys[i];
        }
        for (int i = internal.keyCount; i >= keyIdx + 1; i--) {
            internal.children[i + 1] = internal.children[i];
        }
        internal.keys[keyIdx] = key;
        internal.children[keyIdx + 1] = rightChild;
        internal.keyCount++;
    }

    private SplitResult splitInternal(InternalNode internal) {
        int mid = internal.keyCount / 2;
        int pushedKey = internal.keys[mid];

        InternalNode right = new InternalNode(order);
        int kWrite = 0;
        for (int i = mid + 1; i < internal.keyCount; i++) {
            right.keys[kWrite++] = internal.keys[i];
        }
        int cWrite = 0;
        for (int i = mid + 1; i <= internal.keyCount; i++) {
            right.children[cWrite++] = internal.children[i];
        }
        right.keyCount = kWrite;
        internal.keyCount = mid;

        return new SplitResult(pushedKey, right);
    }

    /**
     * Deletes {@code key} from the leaf node and resolves underflow via sibling
     * borrowing or merging, shrinking the root if it becomes empty.
     *
     * <p>Time Complexity: O(log_m n), Space Complexity: O(log_m n) recursion stack
     *
     * @param key integer key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int key) {
        if (root == null || !search(key)) {
            return false;
        }
        deleteRec(root, key);
        if (root.isLeaf()) {
            if (root.keyCount == 0) {
                root = null;
            }
        } else {
            InternalNode internalRoot = (InternalNode) root;
            if (internalRoot.keyCount == 0) {
                root = internalRoot.children[0];
            }
        }
        return true;
    }

    private void deleteRec(Node node, int key) {
        if (node.isLeaf()) {
            LeafNode leaf = (LeafNode) node;
            int idx = -1;
            for (int i = 0; i < leaf.keyCount; i++) {
                if (leaf.keys[i] == key) {
                    idx = i;
                    break;
                }
            }
            if (idx != -1) {
                for (int i = idx + 1; i < leaf.keyCount; i++) {
                    leaf.keys[i - 1] = leaf.keys[i];
                }
                leaf.keyCount--;
            }
            return;
        }

        InternalNode internal = (InternalNode) node;
        int childIdx = 0;
        while (childIdx < internal.keyCount && key >= internal.keys[childIdx]) {
            childIdx++;
        }

        deleteRec(internal.children[childIdx], key);

        Node child = internal.children[childIdx];
        if (child.keyCount < minKeys) {
            rebalanceChild(internal, childIdx);
        }
    }

    private void rebalanceChild(InternalNode parent, int childIdx) {
        if (parent.children[childIdx].isLeaf()) {
            LeafNode child = (LeafNode) parent.children[childIdx];
            if (childIdx > 0 && parent.children[childIdx - 1].keyCount > minKeys) {
                LeafNode left = (LeafNode) parent.children[childIdx - 1];
                for (int i = child.keyCount - 1; i >= 0; i--) {
                    child.keys[i + 1] = child.keys[i];
                }
                child.keys[0] = left.keys[--left.keyCount];
                child.keyCount++;
                parent.keys[childIdx - 1] = child.keys[0];
            } else if (childIdx < parent.keyCount && parent.children[childIdx + 1].keyCount > minKeys) {
                LeafNode right = (LeafNode) parent.children[childIdx + 1];
                child.keys[child.keyCount++] = right.keys[0];
                for (int i = 1; i < right.keyCount; i++) {
                    right.keys[i - 1] = right.keys[i];
                }
                right.keyCount--;
                parent.keys[childIdx] = right.keys[0];
            } else if (childIdx > 0) {
                mergeLeaves(parent, childIdx - 1);
            } else {
                mergeLeaves(parent, childIdx);
            }
        } else {
            InternalNode child = (InternalNode) parent.children[childIdx];
            if (childIdx > 0 && parent.children[childIdx - 1].keyCount > minKeys) {
                InternalNode left = (InternalNode) parent.children[childIdx - 1];
                for (int i = child.keyCount - 1; i >= 0; i--) {
                    child.keys[i + 1] = child.keys[i];
                }
                for (int i = child.keyCount; i >= 0; i--) {
                    child.children[i + 1] = child.children[i];
                }
                child.keys[0] = parent.keys[childIdx - 1];
                child.children[0] = left.children[left.keyCount];
                child.keyCount++;
                parent.keys[childIdx - 1] = left.keys[--left.keyCount];
            } else if (childIdx < parent.keyCount && parent.children[childIdx + 1].keyCount > minKeys) {
                InternalNode right = (InternalNode) parent.children[childIdx + 1];
                child.keys[child.keyCount++] = parent.keys[childIdx];
                child.children[child.keyCount] = right.children[0];
                parent.keys[childIdx] = right.keys[0];
                for (int i = 1; i < right.keyCount; i++) {
                    right.keys[i - 1] = right.keys[i];
                }
                for (int i = 1; i <= right.keyCount; i++) {
                    right.children[i - 1] = right.children[i];
                }
                right.keyCount--;
            } else if (childIdx > 0) {
                mergeInternals(parent, childIdx - 1);
            } else {
                mergeInternals(parent, childIdx);
            }
        }
    }

    private void mergeLeaves(InternalNode parent, int leftIdx) {
        LeafNode left = (LeafNode) parent.children[leftIdx];
        LeafNode right = (LeafNode) parent.children[leftIdx + 1];

        for (int i = 0; i < right.keyCount; i++) {
            left.keys[left.keyCount++] = right.keys[i];
        }
        left.nextLeaf = right.nextLeaf;

        for (int i = leftIdx + 1; i < parent.keyCount; i++) {
            parent.keys[i - 1] = parent.keys[i];
        }
        for (int i = leftIdx + 2; i <= parent.keyCount; i++) {
            parent.children[i - 1] = parent.children[i];
        }
        parent.keyCount--;
    }

    private void mergeInternals(InternalNode parent, int leftIdx) {
        InternalNode left = (InternalNode) parent.children[leftIdx];
        InternalNode right = (InternalNode) parent.children[leftIdx + 1];

        left.keys[left.keyCount++] = parent.keys[leftIdx];
        for (int i = 0; i < right.keyCount; i++) {
            left.keys[left.keyCount + i] = right.keys[i];
        }
        for (int i = 0; i <= right.keyCount; i++) {
            left.children[left.keyCount + i] = right.children[i];
        }
        left.keyCount += right.keyCount;

        for (int i = leftIdx + 1; i < parent.keyCount; i++) {
            parent.keys[i - 1] = parent.keys[i];
        }
        for (int i = leftIdx + 2; i <= parent.keyCount; i++) {
            parent.children[i - 1] = parent.children[i];
        }
        parent.keyCount--;
    }

    /**
     * Navigates to the leaf containing {@code start} and walks {@code nextLeaf} pointers
     * to collect all keys in {@code [start, end]}.
     *
     * <p>Time Complexity: O(log_m n + k) where {@code k} is result count; Space Complexity: O(k)
     *
     * @param start inclusive lower bound
     * @param end   inclusive upper bound
     * @return sorted list of matching keys
     */
    public List<Integer> rangeQuery(int start, int end) {
        List<Integer> result = new ArrayList<>();
        if (root == null || start > end) {
            return result;
        }
        LeafNode curr = findLeaf(start);
        while (curr != null) {
            for (int i = 0; i < curr.keyCount; i++) {
                int k = curr.keys[i];
                if (k > end) {
                    return result;
                }
                if (k >= start) {
                    result.add(k);
                }
            }
            curr = curr.nextLeaf;
        }
        return result;
    }

    /**
     * Prints internal levels and the linked leaf chain {@code Leaf1 -> Leaf2 -> null}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(n)
     */
    public void display() {
        if (root == null) {
            System.out.println("  [B+ Tree is empty]");
            return;
        }
        Queue<Node> queue = new LinkedList<>();
        queue.offer(root);
        int level = 0;
        LeafNode firstLeaf = null;

        while (!queue.isEmpty()) {
            int count = queue.size();
            StringBuilder sb = new StringBuilder("  Level ").append(level++).append(": ");
            for (int c = 0; c < count; c++) {
                Node curr = queue.poll();
                if (curr.isLeaf() && firstLeaf == null) {
                    firstLeaf = (LeafNode) curr;
                }
                if (c > 0) {
                    sb.append(" | ");
                }
                sb.append("[");
                for (int i = 0; i < curr.keyCount; i++) {
                    if (i > 0) {
                        sb.append(", ");
                    }
                    sb.append(curr.keys[i]);
                }
                sb.append("]");
                if (!curr.isLeaf()) {
                    InternalNode internal = (InternalNode) curr;
                    for (int i = 0; i <= internal.keyCount; i++) {
                        queue.offer(internal.children[i]);
                    }
                }
            }
            System.out.println(sb);
        }

        StringBuilder chain = new StringBuilder("  Leaf Chain: ");
        LeafNode leaf = firstLeaf;
        while (leaf != null) {
            chain.append("[");
            for (int i = 0; i < leaf.keyCount; i++) {
                if (i > 0) {
                    chain.append(", ");
                }
                chain.append(leaf.keys[i]);
            }
            chain.append("] -> ");
            leaf = leaf.nextLeaf;
        }
        chain.append("null");
        System.out.println(chain);
    }

    private LeafNode findLeaf(int key) {
        Node curr = root;
        while (!curr.isLeaf()) {
            InternalNode internal = (InternalNode) curr;
            int i = 0;
            while (i < internal.keyCount && key >= internal.keys[i]) {
                i++;
            }
            curr = internal.children[i];
        }
        return (LeafNode) curr;
    }

    /**
     * Interactive CLI sub-menu for {@link BPlusTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        BPlusTree tree = createSampleBPlusTree();

        while (true) {
            MenuPrinter.printHeader("B+ TREE (order=" + tree.order + ", com.dsa.trees)");
            tree.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Splits, Range Query, Delete)");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Delete Key");
            System.out.println("   4. Search Key");
            System.out.println("   5. Range Query [start, end]");
            System.out.println("   6. Create New B+ Tree (Custom Order m >= 3)");
            System.out.println("   7. View Full BPlusTree.java Source");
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
                            CodeViewer.viewMethod(SOURCE_PATH, "splitLeaf");
                        } else if (mode == 1) {
                            createSampleBPlusTree().display();
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to insert: ");
                            tree.insert(k);
                            tree.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                            CodeViewer.viewMethod(SOURCE_PATH, "rebalanceChild");
                        } else if (mode == 1) {
                            BPlusTree demo = createSampleBPlusTree();
                            demo.delete(20);
                            demo.display();
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to delete: ");
                            System.out.println(tree.delete(k) ? "  Deleted " + k + "." : "  " + k + " not found.");
                            tree.display();
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "search");
                        } else if (mode == 1) {
                            BPlusTree demo = createSampleBPlusTree();
                            System.out.println("  search(25) -> " + demo.search(25) + ", search(99) -> " + demo.search(99));
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to search: ");
                            System.out.println("  search(" + k + ") -> " + tree.search(k));
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "rangeQuery");
                        } else if (mode == 1) {
                            BPlusTree demo = createSampleBPlusTree();
                            System.out.println("  rangeQuery(12, 35) -> " + demo.rangeQuery(12, 35));
                        } else {
                            int start = InputHelper.readInt(scanner, "Enter start key: ");
                            int end = InputHelper.readInt(scanner, "Enter end key: ");
                            System.out.println("  rangeQuery(" + start + ", " + end + ") -> " + tree.rangeQuery(start, end));
                        }
                    }
                    case 6 -> {
                        int ord = InputHelper.readInt(scanner, "Enter order m (>= 3): ");
                        tree = new BPlusTree(ord);
                        System.out.println("  Created empty B+ Tree with order " + ord + ".");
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
        MenuPrinter.printSubHeader("Full Quick Demo: B+ Tree (order = 4)");
        BPlusTree demo = createSampleBPlusTree();
        demo.display();

        System.out.println("\nRange Query [12, 35]: " + demo.rangeQuery(12, 35));

        System.out.println("\nDeleting 20 and 25:");
        demo.delete(20);
        demo.delete(25);
        demo.display();
    }

    private static BPlusTree createSampleBPlusTree() {
        BPlusTree t = new BPlusTree(4);
        for (int k : new int[]{5, 10, 15, 20, 25, 30, 35, 40, 45, 50}) {
            t.insert(k);
        }
        return t;
    }
}

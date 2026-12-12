package com.dsa.trees;

import com.dsa.arrays.ArrayOps;
import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java K-Dimensional Tree (KD-Tree) implementation built from scratch for
 * {@code k >= 1} dimensions (default 2D). Supports insertion, exact point search,
 * dimension-specific minimum lookup, branch-and-bound nearest neighbor search, and
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class KdTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/KdTree.java";

    private static class Node {
        final int[] point;
        Node left;
        Node right;

        Node(int[] point) {
            this.point = ArrayOps.createArray(point);
        }
    }

    private final int k;
    private Node root;

    /**
     * Constructs an empty {@code KdTree} for {@code k}-dimensional points.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param k number of dimensions (must be {@code >= 1})
     * @throws IllegalArgumentException if {@code k < 1}
     */
    public KdTree(int k) {
        if (k < 1) {
            throw new IllegalArgumentException("Dimension k must be >= 1: " + k);
        }
        this.k = k;
        this.root = null;
    }

    /**
     * Inserts a {@code k}-dimensional point into the KD-Tree using {@code depth % k}
     * as the splitting axis.
     *
     * <p>Time Complexity: O(log n) average, O(n) worst; Space Complexity: O(log n) stack
     *
     * @param point coordinate array of length {@code k}
     * @throws IllegalArgumentException if {@code point} is null or {@code point.length != k}
     */
    public void insert(int[] point) {
        validatePoint(point);
        root = insertRec(root, point, 0);
    }

    private Node insertRec(Node node, int[] point, int depth) {
        if (node == null) {
            return new Node(point);
        }
        int axis = depth % k;
        if (point[axis] < node.point[axis]) {
            node.left = insertRec(node.left, point, depth + 1);
        } else {
            node.right = insertRec(node.right, point, depth + 1);
        }
        return node;
    }

    /**
     * Searches for an exact coordinate match in the KD-Tree.
     *
     * <p>Time Complexity: O(log n) average, O(n) worst; Space Complexity: O(log n) stack
     *
     * @param point target coordinates
     * @return {@code true} if the exact point is stored
     * @throws IllegalArgumentException if {@code point} is invalid
     */
    public boolean search(int[] point) {
        validatePoint(point);
        return searchRec(root, point, 0);
    }

    private boolean searchRec(Node node, int[] point, int depth) {
        if (node == null) {
            return false;
        }
        if (pointsEqual(node.point, point)) {
            return true;
        }
        int axis = depth % k;
        if (point[axis] < node.point[axis]) {
            return searchRec(node.left, point, depth + 1);
        }
        return searchRec(node.right, point, depth + 1);
    }

    /**
     * Finds the point with the minimum coordinate along {@code dimension} ({@code 0 <= dimension < k}).
     * Only recurses left when {@code currentAxis == dimension}; otherwise searches both subtrees.
     *
     * <p>Time Complexity: O(n^(1 - 1/k)) average, Space Complexity: O(log n) stack
     *
     * @param dimension target axis index
     * @return point with minimum value in {@code dimension}, or {@code null} if tree is empty
     * @throws IllegalArgumentException if {@code dimension < 0 || dimension >= k}
     */
    public int[] findMin(int dimension) {
        if (dimension < 0 || dimension >= k) {
            throw new IllegalArgumentException("Dimension " + dimension + " out of range [0, " + (k - 1) + "].");
        }
        Node minNode = findMinRec(root, dimension, 0);
        return minNode == null ? null : ArrayOps.createArray(minNode.point);
    }

    private Node findMinRec(Node node, int targetDim, int depth) {
        if (node == null) {
            return null;
        }
        int axis = depth % k;
        if (axis == targetDim) {
            if (node.left == null) {
                return node;
            }
            return minByDim(node, findMinRec(node.left, targetDim, depth + 1), targetDim);
        }
        Node leftMin = findMinRec(node.left, targetDim, depth + 1);
        Node rightMin = findMinRec(node.right, targetDim, depth + 1);
        return minByDim(node, minByDim(leftMin, rightMin, targetDim), targetDim);
    }

    private Node minByDim(Node a, Node b, int dim) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.point[dim] <= b.point[dim] ? a : b;
    }

    /**
     * Finds the nearest neighbor to {@code target} using branch-and-bound pruning
     * with squared Euclidean distance.
     *
     * <p>Time Complexity: O(log n) average, O(n) worst; Space Complexity: O(log n) stack
     *
     * @param target query point of length {@code k}
     * @return closest stored point, or {@code null} if tree is empty
     * @throws IllegalArgumentException if {@code target} is invalid
     */
    public int[] nearestNeighbor(int[] target) {
        validatePoint(target);
        if (root == null) {
            return null;
        }
        Node[] best = {root};
        long[] bestDistSq = {distSq(root.point, target)};
        nearestRec(root, target, 0, best, bestDistSq);
        return ArrayOps.createArray(best[0].point);
    }

    private void nearestRec(Node node, int[] target, int depth, Node[] best, long[] bestDistSq) {
        if (node == null) {
            return;
        }
        long d = distSq(node.point, target);
        if (d < bestDistSq[0]) {
            bestDistSq[0] = d;
            best[0] = node;
        }
        if (bestDistSq[0] == 0) {
            return;
        }

        int axis = depth % k;
        long diff = (long) target[axis] - (long) node.point[axis];
        Node near = diff < 0 ? node.left : node.right;
        Node far = diff < 0 ? node.right : node.left;

        nearestRec(near, target, depth + 1, best, bestDistSq);
        if (diff * diff < bestDistSq[0]) {
            nearestRec(far, target, depth + 1, best, bestDistSq);
        }
    }

    /**
     * Prints an indented ASCII representation of the KD-Tree labeling each node
     * with its coordinates and splitting axis.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(h)
     */
    public void display() {
        if (root == null) {
            System.out.println("  [KD-Tree is empty]");
            return;
        }
        displayRec(root, 0);
    }

    private void displayRec(Node node, int depth) {
        if (node == null) {
            return;
        }
        displayRec(node.right, depth + 1);
        System.out.println("  " + "      ".repeat(depth)
                + formatPoint(node.point) + " [axis=" + (depth % k) + "]");
        displayRec(node.left, depth + 1);
    }

    private long distSq(int[] a, int[] b) {
        long sum = 0;
        for (int i = 0; i < k; i++) {
            long d = (long) a[i] - (long) b[i];
            sum += d * d;
        }
        return sum;
    }

    private boolean pointsEqual(int[] a, int[] b) {
        for (int i = 0; i < k; i++) {
            if (a[i] != b[i]) {
                return false;
            }
        }
        return true;
    }

    private void validatePoint(int[] point) {
        if (point == null || point.length != k) {
            throw new IllegalArgumentException(
                    "Point must have exactly " + k + " coordinates.");
        }
    }

    private static String formatPoint(int[] p) {
        if (p == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder("(");
        for (int i = 0; i < p.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(p[i]);
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * Interactive CLI sub-menu for {@link KdTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        KdTree kd = createSampleKdTree();

        while (true) {
            MenuPrinter.printHeader("KD-TREE (k=" + kd.k + ", com.dsa.trees)");
            kd.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Insert Point");
            System.out.println("   3. Search Exact Point");
            System.out.println("   4. Find Minimum in Dimension");
            System.out.println("   5. Nearest Neighbor Search");
            System.out.println("   6. Create New KD-Tree (Custom k >= 1)");
            System.out.println("   7. View Full KdTree.java Source");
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
                        } else if (mode == 1) {
                            createSampleKdTree().display();
                        } else {
                            int[] pt = InputHelper.readIntArray(scanner, "Enter " + kd.k + " space-separated coordinates: ");
                            kd.insert(pt);
                            kd.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "search");
                        } else if (mode == 1) {
                            KdTree demo = createSampleKdTree();
                            System.out.println("  search((17, 15)) -> " + demo.search(new int[]{17, 15}));
                            System.out.println("  search((99, 99)) -> " + demo.search(new int[]{99, 99}));
                        } else {
                            int[] pt = InputHelper.readIntArray(scanner, "Enter " + kd.k + " coordinates to search: ");
                            System.out.println("  search(" + formatPoint(pt) + ") -> " + kd.search(pt));
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "findMin");
                        } else if (mode == 1) {
                            KdTree demo = createSampleKdTree();
                            System.out.println("  findMin(dim=0) -> " + formatPoint(demo.findMin(0)));
                            System.out.println("  findMin(dim=1) -> " + formatPoint(demo.findMin(1)));
                        } else {
                            int dim = InputHelper.readInt(scanner, "Enter dimension (0.." + (kd.k - 1) + "): ");
                            System.out.println("  findMin(" + dim + ") -> " + formatPoint(kd.findMin(dim)));
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "nearestNeighbor");
                        } else if (mode == 1) {
                            KdTree demo = createSampleKdTree();
                            System.out.println("  nearestNeighbor((9, 2)) -> "
                                    + formatPoint(demo.nearestNeighbor(new int[]{9, 2})));
                        } else {
                            int[] pt = InputHelper.readIntArray(scanner, "Enter " + kd.k + " target coordinates: ");
                            System.out.println("  nearestNeighbor -> " + formatPoint(kd.nearestNeighbor(pt)));
                        }
                    }
                    case 6 -> {
                        int dim = InputHelper.readInt(scanner, "Enter dimension k (>= 1): ");
                        kd = new KdTree(dim);
                        System.out.println("  Created empty " + dim + "D KD-Tree.");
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
        MenuPrinter.printSubHeader("Full Quick Demo: 2D KD-Tree");
        KdTree demo = createSampleKdTree();
        demo.display();
        System.out.println("\n  search((17, 15))        = " + demo.search(new int[]{17, 15}));
        System.out.println("  findMin(dim=0 [x])      = " + formatPoint(demo.findMin(0)));
        System.out.println("  findMin(dim=1 [y])      = " + formatPoint(demo.findMin(1)));
        System.out.println("  nearestNeighbor((9, 2)) = " + formatPoint(demo.nearestNeighbor(new int[]{9, 2})));
    }

    private static KdTree createSampleKdTree() {
        KdTree t = new KdTree(2);
        int[][] pts = {{3, 6}, {17, 15}, {13, 15}, {6, 12}, {9, 1}, {2, 7}, {10, 19}};
        for (int[] p : pts) {
            t.insert(p);
        }
        return t;
    }
}

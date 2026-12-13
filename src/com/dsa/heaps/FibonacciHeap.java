package com.dsa.heaps;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Min-Fibonacci Heap implementation built from scratch using circular
 * doubly-linked root and child lists, degree consolidation, and cascading cuts.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class FibonacciHeap {

    private static final String SOURCE_PATH = "src/com/dsa/heaps/FibonacciHeap.java";

    /**
     * Node in a Fibonacci Heap participating in circular doubly-linked lists.
     */
    public static class Node {
        int key;
        int degree;
        boolean mark;
        Node parent;
        Node child;
        Node left;
        Node right;

        Node(int key) {
            this.key = key;
            this.left = this;
            this.right = this;
        }
    }

    private Node min;
    private int size;

    /**
     * Constructs an empty {@code FibonacciHeap}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public FibonacciHeap() {
        this.min = null;
        this.size = 0;
    }

    /**
     * Inserts {@code key} as a singleton tree in the circular root list.
     *
     * <p>Time Complexity: O(1) amortized, Space Complexity: O(1)
     *
     * @param key integer key to insert
     */
    public void insert(int key) {
        Node node = new Node(key);
        addToRootList(node);
        if (min == null || node.key < min.key) {
            min = node;
        }
        size++;
    }

    /**
     * Returns the minimum key without removing it.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return minimum key
     * @throws IllegalStateException if the heap is empty
     */
    public int peekMin() {
        if (min == null) {
            throw new IllegalStateException("Fibonacci Heap is empty.");
        }
        return min.key;
    }

    /**
     * Removes and returns the minimum key, promoting its children to the root list
     * and consolidating trees by degree.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(log n)
     *
     * @return extracted minimum key
     * @throws IllegalStateException if the heap is empty
     */
    public int extractMin() {
        if (min == null) {
            throw new IllegalStateException("Fibonacci Heap is empty.");
        }
        Node z = min;
        if (z.child != null) {
            int childCount = z.degree;
            Node curr = z.child;
            for (int i = 0; i < childCount; i++) {
                Node next = curr.right;
                curr.parent = null;
                curr.mark = false;
                addToRootList(curr);
                curr = next;
            }
        }

        if (z == z.right) {
            min = null;
        } else {
            Node nextMin = z.right;
            removeFromList(z);
            min = nextMin;
            consolidate();
        }
        size--;
        return z.key;
    }

    /**
     * Decreases the key of the first node matching {@code oldKey} to {@code newKey},
     * performing a cut and cascading cut if heap order with the parent is violated.
     *
     * <p>Time Complexity: O(n) lookup + O(1) amortized cut, Space Complexity: O(1)
     *
     * @param oldKey existing key to locate
     * @param newKey replacement key (must be {@code <= oldKey})
     * @return {@code true} if {@code oldKey} was found and updated, {@code false} otherwise
     * @throws IllegalArgumentException if {@code newKey > oldKey}
     */
    public boolean decreaseKey(int oldKey, int newKey) {
        if (newKey > oldKey) {
            throw new IllegalArgumentException(
                    "New key (" + newKey + ") cannot be greater than old key (" + oldKey + ").");
        }
        Node x = findNode(min, oldKey);
        if (x == null) {
            return false;
        }
        decreaseKeyNode(x, newKey);
        return true;
    }

    private void decreaseKeyNode(Node x, int newKey) {
        x.key = newKey;
        Node y = x.parent;
        if (y != null && x.key < y.key) {
            cut(x, y);
            cascadingCut(y);
        }
        if (x.key < min.key) {
            min = x;
        }
    }

    /**
     * Deletes the first node matching {@code key} by decreasing it to {@code Integer.MIN_VALUE}
     * and calling {@link #extractMin()}.
     *
     * <p>Time Complexity: O(n) lookup + O(log n) amortized extract, Space Complexity: O(log n)
     *
     * @param key key to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     */
    public boolean delete(int key) {
        Node x = findNode(min, key);
        if (x == null) {
            return false;
        }
        decreaseKeyNode(x, Integer.MIN_VALUE);
        extractMin();
        return true;
    }

    /**
     * Concatenates {@code other}'s circular root list into {@code this} in {@code O(1)} time,
     * updates {@code min} and {@code size}, and empties {@code other}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param other another {@code FibonacciHeap} to absorb
     */
    public void merge(FibonacciHeap other) {
        if (other == null || other == this || other.min == null) {
            return;
        }
        if (this.min == null) {
            this.min = other.min;
            this.size = other.size;
        } else {
            Node thisRight = this.min.right;
            Node otherLeft = other.min.left;

            this.min.right = other.min;
            other.min.left = this.min;
            thisRight.left = otherLeft;
            otherLeft.right = thisRight;

            if (other.min.key < this.min.key) {
                this.min = other.min;
            }
            this.size += other.size;
        }
        other.min = null;
        other.size = 0;
    }

    /**
     * Consolidates root trees of equal degree using a degree table after {@link #extractMin()}.
     *
     * <p>Time Complexity: O(log n) amortized, Space Complexity: O(log n)
     */
    private void consolidate() {
        int maxDegree = Math.max(4, (int) Math.floor(Math.log(Math.max(1, size)) / Math.log(1.618)) + 3);
        Node[] degreeTable = new Node[maxDegree];

        int rootCount = 0;
        Node curr = min;
        if (curr != null) {
            do {
                rootCount++;
                curr = curr.right;
            } while (curr != min);
        }

        Node[] roots = new Node[rootCount];
        curr = min;
        for (int i = 0; i < rootCount; i++) {
            roots[i] = curr;
            curr = curr.right;
        }

        for (Node w : roots) {
            Node x = w;
            int d = x.degree;
            while (d < degreeTable.length && degreeTable[d] != null) {
                Node y = degreeTable[d];
                if (y.key < x.key) {
                    Node tmp = x;
                    x = y;
                    y = tmp;
                }
                link(y, x);
                degreeTable[d] = null;
                d++;
            }
            if (d < degreeTable.length) {
                degreeTable[d] = x;
            }
        }

        min = null;
        for (Node node : degreeTable) {
            if (node != null) {
                node.left = node;
                node.right = node;
                node.parent = null;
                addToRootList(node);
                if (min == null || node.key < min.key) {
                    min = node;
                }
            }
        }
    }

    /**
     * Makes root {@code y} a child of root {@code x} during consolidation.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    private void link(Node y, Node x) {
        removeFromList(y);
        y.parent = x;
        y.mark = false;
        if (x.child == null) {
            x.child = y;
            y.left = y;
            y.right = y;
        } else {
            Node childRight = x.child.right;
            x.child.right = y;
            y.left = x.child;
            y.right = childRight;
            childRight.left = y;
        }
        x.degree++;
    }

    /**
     * Cuts child {@code x} from parent {@code y} and promotes {@code x} to the root list.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    private void cut(Node x, Node y) {
        if (x.right == x) {
            y.child = null;
        } else {
            if (y.child == x) {
                y.child = x.right;
            }
            removeFromList(x);
        }
        y.degree--;
        addToRootList(x);
        x.parent = null;
        x.mark = false;
    }

    /**
     * Performs cascading cuts up the ancestor chain if {@code y} was already marked.
     *
     * <p>Time Complexity: O(1) amortized, Space Complexity: O(log n) recursion stack
     */
    private void cascadingCut(Node y) {
        Node z = y.parent;
        if (z != null) {
            if (!y.mark) {
                y.mark = true;
            } else {
                cut(y, z);
                cascadingCut(z);
            }
        }
    }

    private Node findNode(Node start, int key) {
        if (start == null) {
            return null;
        }
        Node curr = start;
        do {
            if (curr.key == key) {
                return curr;
            }
            Node foundInChild = findNode(curr.child, key);
            if (foundInChild != null) {
                return foundInChild;
            }
            curr = curr.right;
        } while (curr != start);
        return null;
    }

    private void addToRootList(Node node) {
        if (min == null) {
            node.left = node;
            node.right = node;
            min = node;
        } else {
            Node minRight = min.right;
            min.right = node;
            node.left = min;
            node.right = minRight;
            minRight.left = node;
        }
    }

    private void removeFromList(Node node) {
        node.left.right = node.right;
        node.right.left = node.left;
        node.left = node;
        node.right = node;
    }

    /**
     * Checks whether the Fibonacci Heap is empty.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return min == null;
    }

    /**
     * Returns the total number of nodes in the Fibonacci Heap.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return node count
     */
    public int size() {
        return size;
    }

    /**
     * Prints the root list and each root's indented tree hierarchy showing
     * {@code key (deg=D, mark=M)}.
     *
     * <p>Time Complexity: O(n), Space Complexity: O(log n)
     */
    public void display() {
        if (min == null) {
            System.out.println("  [Fibonacci Heap is empty]");
            return;
        }
        System.out.println("  Fibonacci Heap (size=" + size + ", min=" + min.key + "):");
        Node curr = min;
        int rootIdx = 0;
        do {
            System.out.println("  Root #" + (++rootIdx) + ":");
            displayNode(curr, 1);
            curr = curr.right;
        } while (curr != min);
    }

    private void displayNode(Node node, int indent) {
        System.out.println("  " + "  ".repeat(indent) + node.key
                + " (deg=" + node.degree + ", mark=" + node.mark + ")");
        if (node.child != null) {
            Node c = node.child;
            do {
                displayNode(c, indent + 1);
                c = c.right;
            } while (c != node.child);
        }
    }

    /**
     * Interactive CLI sub-menu for {@link FibonacciHeap} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        FibonacciHeap fh = createSampleHeap();

        while (true) {
            MenuPrinter.printHeader("FIBONACCI HEAP (com.dsa.heaps)");
            fh.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo (Consolidation, Cut & Merge)");
            System.out.println("   2. Insert Key");
            System.out.println("   3. Peek Min");
            System.out.println("   4. Extract Min");
            System.out.println("   5. Decrease Key");
            System.out.println("   6. Delete Key");
            System.out.println("   7. Merge with Another Heap");
            System.out.println("   8. View Full FibonacciHeap.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 8);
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
                            FibonacciHeap demo = new FibonacciHeap();
                            demo.insert(20);
                            demo.insert(10);
                            demo.insert(30);
                            demo.display();
                        } else {
                            fh.insert(InputHelper.readInt(scanner, "Enter key to insert: "));
                            fh.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "peekMin");
                        } else {
                            System.out.println("  peekMin() = " + fh.peekMin());
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "extractMin");
                            CodeViewer.viewMethod(SOURCE_PATH, "consolidate");
                        } else if (mode == 1) {
                            FibonacciHeap demo = createSampleHeap();
                            System.out.println("  extractMin() -> " + demo.extractMin());
                            demo.display();
                        } else {
                            System.out.println("  extractMin() -> " + fh.extractMin());
                            fh.display();
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "decreaseKey");
                            CodeViewer.viewMethod(SOURCE_PATH, "cut");
                            CodeViewer.viewMethod(SOURCE_PATH, "cascadingCut");
                        } else if (mode == 1) {
                            FibonacciHeap demo = createSampleHeap();
                            demo.extractMin(); // consolidate so child trees exist
                            System.out.println("  After extractMin() consolidation:");
                            demo.display();
                            System.out.println("  decreaseKey(30, 2) -> " + demo.decreaseKey(30, 2));
                            demo.display();
                        } else {
                            int oldK = InputHelper.readInt(scanner, "Enter existing key: ");
                            int newK = InputHelper.readInt(scanner, "Enter new smaller key: ");
                            System.out.println(fh.decreaseKey(oldK, newK)
                                    ? "  Decreased " + oldK + " -> " + newK + "."
                                    : "  Key " + oldK + " not found.");
                            fh.display();
                        }
                    }
                    case 6 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                        } else if (mode == 1) {
                            FibonacciHeap demo = createSampleHeap();
                            System.out.println("  delete(25) -> " + demo.delete(25));
                            demo.display();
                        } else {
                            int k = InputHelper.readInt(scanner, "Enter key to delete: ");
                            System.out.println(fh.delete(k) ? "  Deleted " + k + "." : "  Key " + k + " not found.");
                            fh.display();
                        }
                    }
                    case 7 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "merge");
                        } else if (mode == 1) {
                            FibonacciHeap h1 = createSampleHeap();
                            FibonacciHeap h2 = new FibonacciHeap();
                            h2.insert(3);
                            h2.insert(18);
                            h1.merge(h2);
                            h1.display();
                        } else {
                            int[] arr = InputHelper.readIntArray(scanner, "Enter keys for second heap: ");
                            FibonacciHeap other = new FibonacciHeap();
                            for (int v : arr) {
                                other.insert(v);
                            }
                            fh.merge(other);
                            fh.display();
                        }
                    }
                    case 8 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalStateException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Fibonacci Heap");
        FibonacciHeap demo = createSampleHeap();
        System.out.println("1. Inserted [15, 10, 25, 30, 5, 40]:");
        demo.display();

        System.out.println("\n2. extractMin() -> " + demo.extractMin() + " (triggers degree consolidation):");
        demo.display();

        System.out.println("\n3. decreaseKey(30, 2) -> " + demo.decreaseKey(30, 2) + " (triggers cut to root list):");
        demo.display();

        FibonacciHeap other = new FibonacciHeap();
        other.insert(1);
        other.insert(50);
        System.out.println("\n4. Merging second heap [1, 50] in O(1):");
        demo.merge(other);
        demo.display();
    }

    private static FibonacciHeap createSampleHeap() {
        FibonacciHeap fh = new FibonacciHeap();
        for (int k : new int[]{15, 10, 25, 30, 5, 40}) {
            fh.insert(k);
        }
        return fh;
    }
}

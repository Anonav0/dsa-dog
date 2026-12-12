package com.dsa.disjointset;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Interactive CLI module for Topic 11: Disjoint Set (Union-Find) with Tri-Mode
 * execution and live {@link CodeViewer} integration.
 */
public class DisjointSetModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/disjointset/DisjointSet.java";

    private enum UnionMode {
        BASIC,
        BY_RANK,
        BY_SIZE
    }

    @Override
    public String getName() {
        return "Disjoint Set (Union-Find)";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 11: DISJOINT SET / UNION-FIND (com.dsa.disjointset)");
            System.out.println("   1. Basic Find & Union");
            System.out.println("   2. Find with Path Compression");
            System.out.println("   3. Union by Rank");
            System.out.println("   4. Union by Size");
            System.out.println("   5. Run Full Quick Demo");
            System.out.println("   6. View Full DisjointSet.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1 -> handleBasic(scanner);
                    case 2 -> handlePathCompression(scanner);
                    case 3 -> handleBalancedUnion(scanner, UnionMode.BY_RANK, "Union by Rank", "unionByRank");
                    case 4 -> handleBalancedUnion(scanner, UnionMode.BY_SIZE, "Union by Size", "unionBySize");
                    case 5 -> {
                        runFullQuickDemo();
                        InputHelper.waitForEnter(scanner);
                    }
                    case 6 -> {
                        CodeViewer.viewFile(SOURCE_PATH);
                        InputHelper.waitForEnter(scanner);
                    }
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private void handleBasic(Scanner scanner) {
        MenuPrinter.printSubHeader("Basic Find & Union");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findBasic");
            CodeViewer.viewMethod(SOURCE_PATH, "unionBasic");
            InputHelper.waitForEnter(scanner);
            return;
        }
        if (mode == 1) {
            DisjointSet ds = new DisjointSet(5);
            ds.unionBasic(0, 1);
            ds.unionBasic(1, 2);
            ds.unionBasic(2, 3);
            ds.display();
            System.out.println("  findBasic(0) = " + ds.findBasic(0));
            System.out.println("  unionBasic(0, 3) (already connected) -> " + ds.unionBasic(0, 3));
            InputHelper.waitForEnter(scanner);
            return;
        }
        runCustomInteractive(scanner, UnionMode.BASIC);
    }

    private void handlePathCompression(Scanner scanner) {
        MenuPrinter.printSubHeader("Find with Path Compression");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findWithPathCompression");
            InputHelper.waitForEnter(scanner);
            return;
        }
        if (mode == 1) {
            DisjointSet ds = new DisjointSet(5);
            ds.unionBasic(0, 1);
            ds.unionBasic(1, 2);
            ds.unionBasic(2, 3);
            ds.unionBasic(3, 4);
            System.out.println("  Before findWithPathCompression(0) [skewed chain 0->1->2->3->4]:");
            ds.display();
            System.out.println("\n  Calling findWithPathCompression(0) -> root = " + ds.findWithPathCompression(0));
            System.out.println("  After Path Compression (every visited node points directly to 4):");
            ds.display();
            InputHelper.waitForEnter(scanner);
            return;
        }
        runCustomInteractive(scanner, UnionMode.BY_RANK);
    }

    private void handleBalancedUnion(Scanner scanner, UnionMode unionMode, String title, String methodName) {
        MenuPrinter.printSubHeader(title);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, methodName);
            InputHelper.waitForEnter(scanner);
            return;
        }
        if (mode == 1) {
            DisjointSet ds = new DisjointSet(6);
            if (unionMode == UnionMode.BY_RANK) {
                ds.unionByRank(0, 1);
                ds.unionByRank(2, 3);
                ds.unionByRank(0, 2);
                ds.unionByRank(4, 5);
                ds.unionByRank(0, 4);
            } else {
                ds.unionBySize(0, 1);
                ds.unionBySize(2, 3);
                ds.unionBySize(2, 4);
                ds.unionBySize(0, 2);
            }
            ds.display();
            System.out.println("  isConnected(1, 3) = " + ds.isConnected(1, 3)
                    + " | componentSize(1) = " + ds.getComponentSize(1));
            InputHelper.waitForEnter(scanner);
            return;
        }
        runCustomInteractive(scanner, unionMode);
    }

    private void runCustomInteractive(Scanner scanner, UnionMode unionMode) {
        int n = InputHelper.readInt(scanner, "Enter number of elements n (> 0): ");
        DisjointSet ds = new DisjointSet(n);

        while (true) {
            MenuPrinter.printDivider();
            ds.display();
            System.out.println("  [1] Union(x, y)  [2] Find(x)  [3] IsConnected(x, y)  [4] ComponentSize(x)  [0] Back");
            int op = InputHelper.readIntInRange(scanner, "Choose operation: ", 0, 4);
            if (op == 0) {
                return;
            }
            try {
                if (op == 1) {
                    int x = InputHelper.readInt(scanner, "Enter x: ");
                    int y = InputHelper.readInt(scanner, "Enter y: ");
                    boolean merged = switch (unionMode) {
                        case BASIC -> ds.unionBasic(x, y);
                        case BY_RANK -> ds.unionByRank(x, y);
                        case BY_SIZE -> ds.unionBySize(x, y);
                    };
                    System.out.println(merged ? "  Merged sets containing " + x + " and " + y + "."
                            : "  " + x + " and " + y + " are already in the same set.");
                } else if (op == 2) {
                    int x = InputHelper.readInt(scanner, "Enter x: ");
                    int root = (unionMode == UnionMode.BASIC)
                            ? ds.findBasic(x)
                            : ds.findWithPathCompression(x);
                    System.out.println("  Root of " + x + " = " + root);
                } else if (op == 3) {
                    int x = InputHelper.readInt(scanner, "Enter x: ");
                    int y = InputHelper.readInt(scanner, "Enter y: ");
                    System.out.println("  isConnected(" + x + ", " + y + ") = " + ds.isConnected(x, y));
                } else {
                    int x = InputHelper.readInt(scanner, "Enter x: ");
                    System.out.println("  Component size of " + x + " = " + ds.getComponentSize(x));
                }
            } catch (IndexOutOfBoundsException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }
        }
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Disjoint Set (Union-Find)");

        System.out.println("1. Skewed Chain (0->1->2->3->4) via unionBasic + Path Compression:");
        DisjointSet chain = new DisjointSet(5);
        chain.unionBasic(0, 1);
        chain.unionBasic(1, 2);
        chain.unionBasic(2, 3);
        chain.unionBasic(3, 4);
        chain.display();
        System.out.println("\n   Calling findWithPathCompression(0) -> root = " + chain.findWithPathCompression(0));
        chain.display();

        System.out.println("\n2. Union by Rank on 6 elements:");
        DisjointSet byRank = new DisjointSet(6);
        byRank.unionByRank(0, 1);
        byRank.unionByRank(2, 3);
        byRank.unionByRank(0, 2);
        byRank.display();
        System.out.println("   isConnected(1, 3)=" + byRank.isConnected(1, 3)
                + ", isConnected(1, 5)=" + byRank.isConnected(1, 5));

        System.out.println("\n3. Union by Size on 5 elements:");
        DisjointSet bySize = new DisjointSet(5);
        bySize.unionBySize(0, 1);
        bySize.unionBySize(2, 3);
        bySize.unionBySize(2, 4);
        bySize.unionBySize(0, 2);
        bySize.display();
        System.out.println("   unionBySize(1, 4) (same set) -> " + bySize.unionBySize(1, 4)
                + " | componentCount=" + bySize.getComponentCount());
    }
}

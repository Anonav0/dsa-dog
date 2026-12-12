package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 6: Trees (Core & Specialized),
 * linking all 8 tree implementations with live {@link CodeViewer} support.
 */
public class TreeModule implements DsaModule {

    private static final String[] SOURCE_FILES = {
            "src/com/dsa/trees/BinaryTree.java",
            "src/com/dsa/trees/NaryTree.java",
            "src/com/dsa/trees/TernarySearchTree.java",
            "src/com/dsa/trees/BTree.java",
            "src/com/dsa/trees/BPlusTree.java",
            "src/com/dsa/trees/CartesianTree.java",
            "src/com/dsa/trees/SplayTree.java",
            "src/com/dsa/trees/KdTree.java"
    };

    @Override
    public String getName() {
        return "Trees (Core & Specialized)";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 6: TREES (com.dsa.trees)");
            System.out.println("   1. Binary Tree (Core Properties & Traversals)");
            System.out.println("   2. N-ary Tree");
            System.out.println("   3. Ternary Search Tree");
            System.out.println("   4. B-Tree");
            System.out.println("   5. B+ Tree");
            System.out.println("   6. Cartesian Tree");
            System.out.println("   7. Splay Tree");
            System.out.println("   8. KD Tree");
            System.out.println("   9. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 9);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> BinaryTree.runMenu(scanner);
                case 2 -> NaryTree.runMenu(scanner);
                case 3 -> TernarySearchTree.runMenu(scanner);
                case 4 -> BTree.runMenu(scanner);
                case 5 -> BPlusTree.runMenu(scanner);
                case 6 -> CartesianTree.runMenu(scanner);
                case 7 -> SplayTree.runMenu(scanner);
                case 8 -> KdTree.runMenu(scanner);
                case 9 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Tree Source Files");
            System.out.println("   1. BinaryTree.java");
            System.out.println("   2. NaryTree.java");
            System.out.println("   3. TernarySearchTree.java");
            System.out.println("   4. BTree.java");
            System.out.println("   5. BPlusTree.java");
            System.out.println("   6. CartesianTree.java");
            System.out.println("   7. SplayTree.java");
            System.out.println("   8. KdTree.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-8): ", 0, 8);
            if (choice == 0) {
                return;
            }
            CodeViewer.viewFile(SOURCE_FILES[choice - 1]);
            InputHelper.waitForEnter(scanner);
        }
    }
}

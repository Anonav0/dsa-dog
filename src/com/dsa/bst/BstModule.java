package com.dsa.bst;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 7: Binary Search Trees (Standard BST,
 * AVL Tree, and Red-Black Tree) with live {@link CodeViewer} integration.
 */
public class BstModule implements DsaModule {

    @Override
    public String getName() {
        return "Binary Search Trees (BST, AVL, Red-Black)";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 7: BINARY SEARCH TREES (com.dsa.bst)");
            System.out.println("   1. Standard Binary Search Tree");
            System.out.println("   2. AVL Tree (Self-Balancing)");
            System.out.println("   3. Red-Black Tree (Self-Balancing)");
            System.out.println("   4. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> BinarySearchTree.runMenu(scanner);
                case 2 -> AvlTree.runMenu(scanner);
                case 3 -> RedBlackTree.runMenu(scanner);
                case 4 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View BST Source Files");
            System.out.println("   1. BinarySearchTree.java");
            System.out.println("   2. AvlTree.java");
            System.out.println("   3. RedBlackTree.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-3): ", 0, 3);
            if (choice == 0) {
                return;
            }
            String path = switch (choice) {
                case 1 -> "src/com/dsa/bst/BinarySearchTree.java";
                case 2 -> "src/com/dsa/bst/AvlTree.java";
                case 3 -> "src/com/dsa/bst/RedBlackTree.java";
                default -> null;
            };
            if (path != null) {
                CodeViewer.viewFile(path);
                InputHelper.waitForEnter(scanner);
            }
        }
    }
}

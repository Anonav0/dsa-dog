package com.dsa.linkedlists;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 2: Linked Lists, covering
 * Singly, Doubly, and Circular Linked Lists plus live source inspection.
 */
public class LinkedListModule implements DsaModule {

    @Override
    public String getName() {
        return "Linked Lists";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 2: LINKED LISTS (com.dsa.linkedlists)");
            System.out.println("   1. Singly Linked List");
            System.out.println("   2. Doubly Linked List");
            System.out.println("   3. Circular Linked List");
            System.out.println("   4. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> SinglyLinkedList.runMenu(scanner);
                case 2 -> DoublyLinkedList.runMenu(scanner);
                case 3 -> CircularLinkedList.runMenu(scanner);
                case 4 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Linked List Source Files");
            System.out.println("   1. SinglyLinkedList.java");
            System.out.println("   2. DoublyLinkedList.java");
            System.out.println("   3. CircularLinkedList.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-3): ", 0, 3);
            if (choice == 0) {
                return;
            }
            String path = switch (choice) {
                case 1 -> "src/com/dsa/linkedlists/SinglyLinkedList.java";
                case 2 -> "src/com/dsa/linkedlists/DoublyLinkedList.java";
                case 3 -> "src/com/dsa/linkedlists/CircularLinkedList.java";
                default -> null;
            };
            if (path != null) {
                CodeViewer.viewFile(path);
                InputHelper.waitForEnter(scanner);
            }
        }
    }
}

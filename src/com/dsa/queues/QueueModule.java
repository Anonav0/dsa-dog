package com.dsa.queues;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 4: Queues & Priority Queues,
 * covering Circular Array Queue, Linked List Queue, and Heap-backed Priority Queue.
 */
public class QueueModule implements DsaModule {

    @Override
    public String getName() {
        return "Queues & Priority Queues";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 4: QUEUES & PRIORITY QUEUES (com.dsa.queues)");
            System.out.println("   1. Circular Array Queue");
            System.out.println("   2. Linked List Queue");
            System.out.println("   3. Priority Queue (Heap-Backed)");
            System.out.println("   4. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> ArrayQueue.runMenu(scanner);
                case 2 -> LinkedListQueue.runMenu(scanner);
                case 3 -> CustomPriorityQueue.runMenu(scanner);
                case 4 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Queue Source Files");
            System.out.println("   1. ArrayQueue.java");
            System.out.println("   2. LinkedListQueue.java");
            System.out.println("   3. CustomPriorityQueue.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-3): ", 0, 3);
            if (choice == 0) {
                return;
            }
            String path = switch (choice) {
                case 1 -> "src/com/dsa/queues/ArrayQueue.java";
                case 2 -> "src/com/dsa/queues/LinkedListQueue.java";
                case 3 -> "src/com/dsa/queues/CustomPriorityQueue.java";
                default -> null;
            };
            if (path != null) {
                CodeViewer.viewFile(path);
                InputHelper.waitForEnter(scanner);
            }
        }
    }
}

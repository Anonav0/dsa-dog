package com.dsa.heaps;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 8: Heaps (Binary Min-Heap,
 * Binary Max-Heap, and Fibonacci Heap) with live {@link CodeViewer} integration.
 */
public class HeapModule implements DsaModule {

    @Override
    public String getName() {
        return "Heaps (Binary & Fibonacci)";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 8: HEAPS (com.dsa.heaps)");
            System.out.println("   1. Binary Min-Heap");
            System.out.println("   2. Binary Max-Heap");
            System.out.println("   3. Fibonacci Heap");
            System.out.println("   4. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> BinaryHeap.runMenu(scanner, true);
                case 2 -> BinaryHeap.runMenu(scanner, false);
                case 3 -> FibonacciHeap.runMenu(scanner);
                case 4 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Heap Source Files");
            System.out.println("   1. BinaryHeap.java");
            System.out.println("   2. FibonacciHeap.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-2): ", 0, 2);
            if (choice == 0) {
                return;
            }
            String path = choice == 1
                    ? "src/com/dsa/heaps/BinaryHeap.java"
                    : "src/com/dsa/heaps/FibonacciHeap.java";
            CodeViewer.viewFile(path);
            InputHelper.waitForEnter(scanner);
        }
    }
}

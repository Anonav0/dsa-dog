package com.dsa.hashing;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.hashing.OpenAddressingHashTable.ProbingStrategy;

import java.util.Scanner;

/**
 * Interactive CLI module for Topic 5: Hash Tables, covering Hash Functions,
 * Separate Chaining, and Open Addressing (Linear, Quadratic, Double Hashing)
 * with Tri-Mode and {@link CodeViewer}.
 */
public class HashTableModule implements DsaModule {

    private static final String FUNC_SOURCE = "src/com/dsa/hashing/HashFunctions.java";
    private static final String CHAIN_SOURCE = "src/com/dsa/hashing/ChainingHashTable.java";
    private static final String OPEN_SOURCE = "src/com/dsa/hashing/OpenAddressingHashTable.java";

    @Override
    public String getName() {
        return "Hash Tables";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 5: HASH TABLES (com.dsa.hashing)");
            System.out.println("   1. Hash Functions (Division, Multiplication, Universal)");
            System.out.println("   2. Separate Chaining Hash Table");
            System.out.println("   3. Open Addressing — Linear Probing");
            System.out.println("   4. Open Addressing — Quadratic Probing");
            System.out.println("   5. Open Addressing — Double Hashing");
            System.out.println("   6. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1 -> handleHashFunctions(scanner);
                    case 2 -> handleChaining(scanner);
                    case 3 -> handleOpenAddressing(scanner, ProbingStrategy.LINEAR);
                    case 4 -> handleOpenAddressing(scanner, ProbingStrategy.QUADRATIC);
                    case 5 -> handleOpenAddressing(scanner, ProbingStrategy.DOUBLE_HASHING);
                    case 6 -> viewFullSourceMenu(scanner);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private void handleHashFunctions(Scanner scanner) {
        MenuPrinter.printSubHeader("Hash Functions (Division, Multiplication, Universal)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(FUNC_SOURCE, "divisionHash");
            CodeViewer.viewMethod(FUNC_SOURCE, "multiplicationHash");
            CodeViewer.viewMethod(FUNC_SOURCE, "universalHash");
            InputHelper.waitForEnter(scanner);
            return;
        }

        if (mode == 1) {
            int tableSize = 10;
            int[] keys = {27, 42, -13, 105};
            System.out.println("  Table Size = " + tableSize + " | Universal params: prime=17, a=5, b=3");
            for (int k : keys) {
                int d = HashFunctions.divisionHash(k, tableSize);
                int m = HashFunctions.multiplicationHash(k, tableSize);
                int u = HashFunctions.universalHash(k, tableSize, 5, 3, 17);
                System.out.printf("  key=%4d -> division=%d, multiplication=%d, universal=%d%n", k, d, m, u);
            }
        } else {
            int key = InputHelper.readInt(scanner, "Enter integer key (supports negative): ");
            int tableSize = InputHelper.readIntInRange(scanner, "Enter table size (> 0): ", 1, 100000);
            int prime = InputHelper.readInt(scanner, "Enter prime (> tableSize): ");
            int a = InputHelper.readInt(scanner, "Enter multiplier a (1..prime-1): ");
            int b = InputHelper.readInt(scanner, "Enter offset b (0..prime-1): ");

            System.out.println("  Division Hash       : " + HashFunctions.divisionHash(key, tableSize));
            System.out.println("  Multiplication Hash : " + HashFunctions.multiplicationHash(key, tableSize));
            System.out.println("  Universal Hash      : " + HashFunctions.universalHash(key, tableSize, a, b, prime));
        }
        InputHelper.waitForEnter(scanner);
    }

    private void handleChaining(Scanner scanner) {
        MenuPrinter.printSubHeader("Separate Chaining Hash Table");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            viewMethodMenu(scanner, CHAIN_SOURCE, new String[]{"put", "get", "remove", "loadFactor", "display", "rehash"});
            return;
        }
        if (mode == 1) {
            ChainingHashTable table = new ChainingHashTable(7);
            System.out.println("  Inserting colliding keys (10, 17, 24, -4, 31) into capacity 7:");
            table.put(10, "Ten");
            table.put(17, "Seventeen");
            table.put(24, "TwentyFour");
            table.put(-4, "MinusFour");
            table.put(31, "ThirtyOne");
            table.display();
            System.out.println("  get(17) = " + table.get(17) + " | remove(17) = " + table.remove(17));
            System.out.println("  get(24) after removing 17 = " + table.get(24));
            table.display();
            InputHelper.waitForEnter(scanner);
            return;
        }

        int cap = InputHelper.readIntInRange(scanner, "Enter initial capacity (1..100): ", 1, 100);
        ChainingHashTable table = new ChainingHashTable(cap);
        while (true) {
            MenuPrinter.printDivider();
            table.display();
            System.out.println("  [1] Put (Key, Value)  [2] Get  [3] Remove  [0] Back");
            int op = InputHelper.readIntInRange(scanner, "Choose operation: ", 0, 3);
            if (op == 0) {
                return;
            }
            if (op == 1) {
                int k = InputHelper.readInt(scanner, "Enter integer key: ");
                String v = InputHelper.readString(scanner, "Enter string value: ");
                table.put(k, v);
            } else if (op == 2) {
                int k = InputHelper.readInt(scanner, "Enter key to get: ");
                System.out.println("  Result: " + table.get(k));
            } else {
                int k = InputHelper.readInt(scanner, "Enter key to remove: ");
                System.out.println("  Removed: " + table.remove(k));
            }
        }
    }

    private void handleOpenAddressing(Scanner scanner, ProbingStrategy strategy) {
        MenuPrinter.printSubHeader("Open Addressing — " + strategy);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return;
        }
        if (mode == 3) {
            viewMethodMenu(scanner, OPEN_SOURCE, new String[]{"probeIndex", "put", "get", "remove", "display"});
            return;
        }
        if (mode == 1) {
            OpenAddressingHashTable table = new OpenAddressingHashTable(7, strategy);
            System.out.println("  Inserting colliding keys (10, 17, 24, 15, 22) into capacity 7:");
            table.put(10, "Ten");
            table.put(17, "Seventeen");
            table.put(24, "TwentyFour");
            table.put(15, "Fifteen");
            table.put(22, "TwentyTwo");
            table.display();

            System.out.println("\n  Deleting 17 (creates <DELETED> tombstone) and searching for 24 behind it:");
            System.out.println("  remove(17) = " + table.remove(17));
            System.out.println("  get(24)    = " + table.get(24));
            table.display();
            InputHelper.waitForEnter(scanner);
            return;
        }

        int cap = InputHelper.readIntInRange(scanner, "Enter table capacity (3..100): ", 3, 100);
        OpenAddressingHashTable table = new OpenAddressingHashTable(cap, strategy);
        while (true) {
            MenuPrinter.printDivider();
            table.display();
            System.out.println("  [1] Put (Key, Value)  [2] Get  [3] Remove  [0] Back");
            int op = InputHelper.readIntInRange(scanner, "Choose operation: ", 0, 3);
            if (op == 0) {
                return;
            }
            try {
                if (op == 1) {
                    int k = InputHelper.readInt(scanner, "Enter integer key: ");
                    String v = InputHelper.readString(scanner, "Enter string value: ");
                    table.put(k, v);
                } else if (op == 2) {
                    int k = InputHelper.readInt(scanner, "Enter key to get: ");
                    System.out.println("  Result: " + table.get(k));
                } else {
                    int k = InputHelper.readInt(scanner, "Enter key to remove: ");
                    System.out.println("  Removed: " + table.remove(k));
                }
            } catch (IllegalStateException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }
        }
    }

    private void viewMethodMenu(Scanner scanner, String sourcePath, String[] methods) {
        while (true) {
            MenuPrinter.printSubHeader("View Method (" + sourcePath + ")");
            for (int i = 0; i < methods.length; i++) {
                System.out.printf("   %d. %s%n", i + 1, methods[i]);
            }
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select method: ", 0, methods.length);
            if (choice == 0) {
                return;
            }
            CodeViewer.viewMethod(sourcePath, methods[choice - 1]);
            InputHelper.waitForEnter(scanner);
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Hashing Source Files");
            System.out.println("   1. HashFunctions.java");
            System.out.println("   2. ChainingHashTable.java");
            System.out.println("   3. OpenAddressingHashTable.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-3): ", 0, 3);
            if (choice == 0) {
                return;
            }
            String path = switch (choice) {
                case 1 -> FUNC_SOURCE;
                case 2 -> CHAIN_SOURCE;
                case 3 -> OPEN_SOURCE;
                default -> null;
            };
            if (path != null) {
                CodeViewer.viewFile(path);
                InputHelper.waitForEnter(scanner);
            }
        }
    }
}

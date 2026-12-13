package com.dsa;

import com.dsa.arrays.ArrayModule;
import com.dsa.backtracking.BacktrackingModule;
import com.dsa.bst.BstModule;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.disjointset.DisjointSetModule;
import com.dsa.dp.DynamicProgrammingModule;
import com.dsa.graphs.GraphModule;
import com.dsa.greedy.GreedyModule;
import com.dsa.hashing.HashTableModule;
import com.dsa.heaps.HeapModule;
import com.dsa.linkedlists.LinkedListModule;
import com.dsa.queues.QueueModule;
import com.dsa.searching.SearchingModule;
import com.dsa.sorting.SortingModule;
import com.dsa.stacks.StackModule;
import com.dsa.suffixtree.SuffixTreeModule;
import com.dsa.trees.TreeModule;
import com.dsa.trie.TrieModule;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point and registry-based menu runner for the Modular Java DSA CLI Suite.
 */
public class Main {

    public static void main(String[] args) {
        List<DsaModule> modules = registerModules();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            MenuPrinter.printBanner("MODULAR JAVA DSA CLI SUITE");

            if (modules.isEmpty()) {
                System.out.println("  No DSA modules registered yet.");
                System.out.println("  Add modules in Main.registerModules() as phases are built.");
            } else {
                for (int i = 0; i < modules.size(); i++) {
                    System.out.printf("  %2d. %s%n", i + 1, modules.get(i).getName());
                }
            }

            MenuPrinter.printDivider();
            System.out.println("   0. Exit");

            int choice = InputHelper.readIntInRange(scanner, "Select a module: ", 0, modules.size());
            if (choice == 0) {
                System.out.println("Goodbye!");
                break;
            }

            DsaModule selected = modules.get(choice - 1);
            selected.run(scanner);
        }

        scanner.close();
    }

    private static List<DsaModule> registerModules() {
        List<DsaModule> modules = new ArrayList<>();
        // Register topic modules here as each phase is implemented:
        modules.add(new ArrayModule());
        modules.add(new LinkedListModule());
        modules.add(new StackModule());
        modules.add(new QueueModule());
        modules.add(new SearchingModule());
        modules.add(new SortingModule());
        modules.add(new HashTableModule());
        modules.add(new TrieModule());
        modules.add(new DisjointSetModule());
        modules.add(new BstModule());
        modules.add(new TreeModule());
        modules.add(new HeapModule());
        modules.add(new SuffixTreeModule());
        modules.add(new GraphModule());
        modules.add(new GreedyModule());
        modules.add(new BacktrackingModule());
        modules.add(new DynamicProgrammingModule());
        return modules;
    }
}

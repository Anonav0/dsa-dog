package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Unified interactive CLI module for Topic 12: Graphs (Complete Suite),
 * linking all 8 graph sub-modules with live {@link CodeViewer} integration.
 */
public class GraphModule implements DsaModule {

    private static final String[] SOURCE_FILES = {
            "src/com/dsa/graphs/AdjacencyMatrixGraph.java",
            "src/com/dsa/graphs/AdjacencyListGraph.java",
            "src/com/dsa/graphs/GraphTraversals.java",
            "src/com/dsa/graphs/ShortestPathAlgorithms.java",
            "src/com/dsa/graphs/MstAlgorithms.java",
            "src/com/dsa/graphs/GraphConnectivity.java",
            "src/com/dsa/graphs/CycleAndTopoSort.java",
            "src/com/dsa/graphs/FlowNetworkAlgorithms.java"
    };

    @Override
    public String getName() {
        return "Graphs (Complete Suite)";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 12: GRAPHS — COMPLETE SUITE (com.dsa.graphs)");
            System.out.println("   1. Graph Representations (Adjacency Matrix & List)");
            System.out.println("   2. Graph Traversals (DFS & BFS)");
            System.out.println("   3. Shortest Path Algorithms (Dijkstra, Bellman-Ford, Floyd-Warshall)");
            System.out.println("   4. Minimum Spanning Tree (Kruskal's & Prim's)");
            System.out.println("   5. Connectivity & Paths (Tarjan, Hamiltonian, Eulerian, Islands, Closure)");
            System.out.println("   6. Cycle Detection & Topological Sorting (Kahn's, All Sorts, DAG Longest Path)");
            System.out.println("   7. Flow Networks (Ford-Fulkerson, Edmonds-Karp, Dinic's)");
            System.out.println("   8. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 8);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> representationsMenu(scanner);
                case 2 -> GraphTraversals.runMenu(scanner);
                case 3 -> ShortestPathAlgorithms.runMenu(scanner);
                case 4 -> MstAlgorithms.runMenu(scanner);
                case 5 -> GraphConnectivity.runMenu(scanner);
                case 6 -> CycleAndTopoSort.runMenu(scanner);
                case 7 -> FlowNetworkAlgorithms.runMenu(scanner);
                case 8 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void representationsMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("Graph Representations");
            System.out.println("   1. Adjacency Matrix Graph");
            System.out.println("   2. Adjacency List Graph");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select representation (0-2): ", 0, 2);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> AdjacencyMatrixGraph.runMenu(scanner);
                case 2 -> AdjacencyListGraph.runMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Graph Source Files");
            System.out.println("   1. AdjacencyMatrixGraph.java");
            System.out.println("   2. AdjacencyListGraph.java");
            System.out.println("   3. GraphTraversals.java");
            System.out.println("   4. ShortestPathAlgorithms.java");
            System.out.println("   5. MstAlgorithms.java");
            System.out.println("   6. GraphConnectivity.java");
            System.out.println("   7. CycleAndTopoSort.java");
            System.out.println("   8. FlowNetworkAlgorithms.java");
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

package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.graphs.AdjacencyListGraph.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java Graph Cycle Detection (Undirected & Directed) and Topological Sorting
 * Algorithms (Kahn's BFS, All Topological Sortings, Longest Path in a DAG).
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class CycleAndTopoSort {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/CycleAndTopoSort.java";
    private static final int MAX_TOPO_ORDERINGS = 100;

    /**
     * Negative infinity sentinel for Longest Path in a DAG.
     */
    public static final int NEG_INF = Integer.MIN_VALUE / 4;

    private CycleAndTopoSort() {
    }

    /**
     * Detects whether an undirected graph contains a cycle using DFS with parent tracking
     * across all connected components.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph undirected graph
     * @return {@code true} if a cycle exists
     * @throws IllegalArgumentException if {@code graph} is null or directed
     */
    public static boolean hasCycleUndirected(AdjacencyListGraph graph) {
        if (graph == null || graph.isDirected()) {
            throw new IllegalArgumentException("hasCycleUndirected requires a non-null undirected graph.");
        }
        int v = graph.getVertices();
        boolean[] visited = new boolean[v];
        for (int i = 0; i < v; i++) {
            if (!visited[i] && undirectedCycleDfs(graph, i, -1, visited)) {
                return true;
            }
        }
        return false;
    }

    private static boolean undirectedCycleDfs(AdjacencyListGraph graph, int u, int parent, boolean[] visited) {
        visited[u] = true;
        for (Edge e : graph.getNeighbors(u)) {
            if (!visited[e.to]) {
                if (undirectedCycleDfs(graph, e.to, u, visited)) {
                    return true;
                }
            } else if (e.to != parent) {
                return true;
            }
        }
        return false;
    }

    /**
     * Detects whether a directed graph contains a cycle using 3-color DFS
     * ({@code 0 = UNVISITED, 1 = GRAY/VISITING, 2 = BLACK/VISITED}).
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph directed graph
     * @return {@code true} if a directed cycle exists
     * @throws IllegalArgumentException if {@code graph} is null or undirected
     */
    public static boolean hasCycleDirected(AdjacencyListGraph graph) {
        validateDirected(graph, "hasCycleDirected");
        int v = graph.getVertices();
        int[] color = new int[v];
        for (int i = 0; i < v; i++) {
            if (color[i] == 0 && directedCycleDfs(graph, i, color)) {
                return true;
            }
        }
        return false;
    }

    private static boolean directedCycleDfs(AdjacencyListGraph graph, int u, int[] color) {
        color[u] = 1; // GRAY
        for (Edge e : graph.getNeighbors(u)) {
            if (color[e.to] == 1) {
                return true;
            }
            if (color[e.to] == 0 && directedCycleDfs(graph, e.to, color)) {
                return true;
            }
        }
        color[u] = 2; // BLACK
        return false;
    }

    /**
     * Computes a Topological Ordering of a Directed Acyclic Graph (DAG) using Kahn's
     * BFS algorithm ({@code inDegree[]}).
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph directed graph
     * @return topological ordering of all vertices
     * @throws IllegalArgumentException if {@code graph} is null or undirected
     * @throws IllegalStateException    if {@code graph} contains a cycle
     */
    public static List<Integer> kahnTopologicalSort(AdjacencyListGraph graph) {
        validateDirected(graph, "kahnTopologicalSort");
        int v = graph.getVertices();
        int[] inDegree = new int[v];
        for (int u = 0; u < v; u++) {
            for (Edge e : graph.getNeighbors(u)) {
                inDegree[e.to]++;
            }
        }

        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < v; i++) {
            if (inDegree[i] == 0) {
                queue.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>(v);
        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);
            for (Edge e : graph.getNeighbors(u)) {
                inDegree[e.to]--;
                if (inDegree[e.to] == 0) {
                    queue.offer(e.to);
                }
            }
        }

        if (order.size() < v) {
            throw new IllegalStateException("Cycle detected — not a DAG; topological sort is impossible.");
        }
        return order;
    }

    /**
     * Generates all valid topological orderings of a DAG using backtracking,
     * capped at {@value #MAX_TOPO_ORDERINGS} orderings.
     *
     * <p>Time Complexity: O(V! * V) worst-case, Space Complexity: O(V) recursion depth
     *
     * @param graph directed acyclic graph
     * @return list of topological orderings
     * @throws IllegalStateException if {@code graph} contains a cycle
     */
    public static List<List<Integer>> findAllTopologicalSorts(AdjacencyListGraph graph) {
        kahnTopologicalSort(graph); // validates directed & acyclic
        int v = graph.getVertices();
        int[] inDegree = new int[v];
        for (int u = 0; u < v; u++) {
            for (Edge e : graph.getNeighbors(u)) {
                inDegree[e.to]++;
            }
        }

        List<List<Integer>> results = new ArrayList<>();
        boolean[] visited = new boolean[v];
        List<Integer> current = new ArrayList<>();
        allTopoDfs(graph, inDegree, visited, current, results);
        return results;
    }

    private static void allTopoDfs(
            AdjacencyListGraph graph, int[] inDegree,
            boolean[] visited, List<Integer> current, List<List<Integer>> results) {
        if (results.size() >= MAX_TOPO_ORDERINGS) {
            return;
        }
        int v = graph.getVertices();
        if (current.size() == v) {
            results.add(new ArrayList<>(current));
            return;
        }
        for (int u = 0; u < v; u++) {
            if (!visited[u] && inDegree[u] == 0) {
                visited[u] = true;
                current.add(u);
                for (Edge e : graph.getNeighbors(u)) {
                    inDegree[e.to]--;
                }

                allTopoDfs(graph, inDegree, visited, current, results);

                for (Edge e : graph.getNeighbors(u)) {
                    inDegree[e.to]++;
                }
                current.remove(current.size() - 1);
                visited[u] = false;
            }
        }
    }

    /**
     * Computes the Longest Path distances from {@code source} to all vertices in a
     * weighted DAG by relaxing edges in topological order.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph  weighted DAG
     * @param source start vertex
     * @return array of longest path distances ({@link #NEG_INF} for unreachable vertices)
     * @throws IllegalStateException if {@code graph} contains a cycle
     */
    public static int[] longestPathInDag(AdjacencyListGraph graph, int source) {
        List<Integer> topo = kahnTopologicalSort(graph);
        if (source < 0 || source >= graph.getVertices()) {
            throw new IndexOutOfBoundsException("Source vertex " + source + " out of bounds.");
        }
        int[] dist = new int[graph.getVertices()];
        Arrays.fill(dist, NEG_INF);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] == NEG_INF) {
                continue;
            }
            for (Edge e : graph.getNeighbors(u)) {
                if (dist[u] + e.weight > dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                }
            }
        }
        return dist;
    }

    private static void validateDirected(AdjacencyListGraph graph, String method) {
        if (graph == null || !graph.isDirected()) {
            throw new IllegalArgumentException(method + " requires a non-null directed graph.");
        }
    }

    /**
     * Interactive CLI sub-menu for {@link CycleAndTopoSort} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("CYCLE DETECTION & TOPOLOGICAL SORT (com.dsa.graphs)");
            System.out.println("   1. Cycle Detection — Undirected Graph");
            System.out.println("   2. Cycle Detection — Directed Graph");
            System.out.println("   3. Topological Sort — Kahn's Algorithm (BFS)");
            System.out.println("   4. Find All Topological Sortings");
            System.out.println("   5. Longest Path in a DAG");
            System.out.println("   6. Run Full Quick Demo");
            System.out.println("   7. View Full CycleAndTopoSort.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 7);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleUndirectedCycle(scanner);
                    case 2 -> shouldPause = handleDirectedCycle(scanner);
                    case 3 -> shouldPause = handleKahn(scanner);
                    case 4 -> shouldPause = handleAllTopo(scanner);
                    case 5 -> shouldPause = handleLongestDag(scanner);
                    case 6 -> runFullQuickDemo();
                    case 7 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IllegalStateException | IndexOutOfBoundsException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static boolean handleUndirectedCycle(Scanner scanner) {
        MenuPrinter.printSubHeader("Cycle Detection — Undirected Graph");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "hasCycleUndirected");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createUndirectedCycleSample() : readGraph(scanner, false, false);
        g.display();
        System.out.println("  hasCycleUndirected = " + hasCycleUndirected(g));
        return true;
    }

    private static boolean handleDirectedCycle(Scanner scanner) {
        MenuPrinter.printSubHeader("Cycle Detection — Directed Graph");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "hasCycleDirected");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createDirectedCycleSample() : readGraph(scanner, true, false);
        g.display();
        System.out.println("  hasCycleDirected = " + hasCycleDirected(g));
        return true;
    }

    private static boolean handleKahn(Scanner scanner) {
        MenuPrinter.printSubHeader("Topological Sort — Kahn's Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "kahnTopologicalSort");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createDagSample() : readGraph(scanner, true, false);
        g.display();
        System.out.println("  Topological Order: " + kahnTopologicalSort(g));
        return true;
    }

    private static boolean handleAllTopo(Scanner scanner) {
        MenuPrinter.printSubHeader("Find All Topological Sortings");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findAllTopologicalSorts");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createDagSample() : readGraph(scanner, true, false);
        g.display();
        List<List<Integer>> all = findAllTopologicalSorts(g);
        System.out.println("  All Topological Sorts (" + all.size() + "):");
        for (List<Integer> ord : all) {
            System.out.println("    " + ord);
        }
        if (all.size() >= MAX_TOPO_ORDERINGS) {
            System.out.println("  [!] Truncated at " + MAX_TOPO_ORDERINGS + " orderings.");
        }
        return true;
    }

    private static boolean handleLongestDag(Scanner scanner) {
        MenuPrinter.printSubHeader("Longest Path in a DAG");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "longestPathInDag");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createWeightedDagSample() : readGraph(scanner, true, true);
        int src = (mode == 1) ? 1 : InputHelper.readInt(scanner, "Enter source vertex: ");
        g.display();
        int[] dist = longestPathInDag(g, src);
        for (int v = 0; v < dist.length; v++) {
            System.out.println("  " + src + " -> " + v + " : "
                    + (dist[v] == NEG_INF ? "-INF (Unreachable)" : dist[v]));
        }
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Cycle Detection & Topological Sort");
        System.out.println("1. Undirected Cycle Sample -> hasCycle = "
                + hasCycleUndirected(createUndirectedCycleSample()));
        System.out.println("2. Directed Cycle Sample   -> hasCycle = "
                + hasCycleDirected(createDirectedCycleSample()));

        AdjacencyListGraph dag = createDagSample();
        System.out.println("\n3. Kahn's Topological Sort: " + kahnTopologicalSort(dag));
        List<List<Integer>> all = findAllTopologicalSorts(dag);
        System.out.println("4. All Topological Sorts (" + all.size() + "): " + all);

        System.out.println("\n5. Longest Path in Weighted DAG from vertex 1:");
        int[] dist = longestPathInDag(createWeightedDagSample(), 1);
        for (int v = 0; v < dist.length; v++) {
            System.out.println("   1 -> " + v + " : " + (dist[v] == NEG_INF ? "-INF (Unreachable)" : dist[v]));
        }
    }

    private static AdjacencyListGraph readGraph(Scanner scanner, boolean directed, boolean weighted) {
        int v = InputHelper.readIntInRange(scanner, "Enter vertices (1..20): ", 1, 20);
        int e = InputHelper.readIntInRange(scanner, "Enter edges (0..100): ", 0, 100);
        AdjacencyListGraph g = new AdjacencyListGraph(v, directed);
        for (int i = 0; i < e; i++) {
            int[] vals = InputHelper.readIntArray(scanner,
                    "Edge " + (i + 1) + (weighted ? " (u v w): " : " (u v): "));
            if (vals.length < (weighted ? 3 : 2)) {
                i--;
                continue;
            }
            if (weighted) {
                g.addEdge(vals[0], vals[1], vals[2]);
            } else {
                g.addEdge(vals[0], vals[1]);
            }
        }
        return g;
    }

    private static AdjacencyListGraph createUndirectedCycleSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, false);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 0);
        g.addEdge(2, 3);
        return g;
    }

    private static AdjacencyListGraph createDirectedCycleSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, true);
        g.addEdge(0, 1);
        g.addEdge(1, 2);
        g.addEdge(2, 0);
        g.addEdge(2, 3);
        return g;
    }

    private static AdjacencyListGraph createDagSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(6, true);
        g.addEdge(5, 2);
        g.addEdge(5, 0);
        g.addEdge(4, 0);
        g.addEdge(4, 1);
        g.addEdge(2, 3);
        g.addEdge(3, 1);
        return g;
    }

    private static AdjacencyListGraph createWeightedDagSample() {
        AdjacencyListGraph g = new AdjacencyListGraph(6, true);
        g.addEdge(0, 1, 5);
        g.addEdge(0, 2, 3);
        g.addEdge(1, 3, 6);
        g.addEdge(1, 2, 2);
        g.addEdge(2, 4, 4);
        g.addEdge(2, 5, 2);
        g.addEdge(2, 3, 7);
        g.addEdge(3, 5, 1);
        g.addEdge(3, 4, -1);
        g.addEdge(4, 5, -2);
        return g;
    }
}

package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.graphs.AdjacencyListGraph.Edge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Pure-Java Shortest Path Algorithms: Dijkstra's, Bellman-Ford, and Floyd-Warshall,
 * operating on {@link AdjacencyListGraph} and weight matrices.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class ShortestPathAlgorithms {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/ShortestPathAlgorithms.java";

    /**
     * Sentinel infinity value chosen to avoid addition overflow during relaxation.
     */
    public static final int INF = Integer.MAX_VALUE / 4;

    /**
     * Result container for single-source shortest path algorithms.
     */
    public static class ShortestPathResult {
        public final int[] distances;
        public final int[] parent;
        public final boolean hasNegativeCycle;

        public ShortestPathResult(int[] distances, int[] parent, boolean hasNegativeCycle) {
            this.distances = distances;
            this.parent = parent;
            this.hasNegativeCycle = hasNegativeCycle;
        }

        /**
         * Reconstructs the shortest path from {@code source} to {@code target}.
         *
         * @param source start vertex
         * @param target destination vertex
         * @return path vertices from {@code source} to {@code target}, or empty if unreachable/negative cycle
         */
        public List<Integer> reconstructPath(int source, int target) {
            List<Integer> path = new ArrayList<>();
            if (hasNegativeCycle || target < 0 || target >= distances.length || distances[target] >= INF) {
                return path;
            }
            for (int curr = target; curr != -1; curr = parent[curr]) {
                path.add(curr);
                if (curr == source) {
                    break;
                }
            }
            Collections.reverse(path);
            if (path.isEmpty() || path.get(0) != source) {
                return new ArrayList<>();
            }
            return path;
        }
    }

    private ShortestPathAlgorithms() {
    }

    /**
     * Computes single-source shortest paths using Dijkstra's algorithm with a min-heap.
     * Rejects graphs containing negative edge weights.
     *
     * <p>Time Complexity: O((V + E) log V), Space Complexity: O(V)
     *
     * @param graph  non-negative weighted graph
     * @param source source vertex
     * @return {@link ShortestPathResult} with distances and parent pointers
     * @throws IllegalArgumentException if any edge has negative weight
     */
    public static ShortestPathResult dijkstra(AdjacencyListGraph graph, int source) {
        validateSource(graph, source);
        int v = graph.getVertices();
        for (int u = 0; u < v; u++) {
            for (Edge e : graph.getNeighbors(u)) {
                if (e.weight < 0) {
                    throw new IllegalArgumentException(
                            "Dijkstra's algorithm does not support negative edge weights (found " + e.weight + ").");
                }
            }
        }

        int[] dist = new int[v];
        int[] parent = new int[v];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{source, 0});

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int u = top[0];
            int currDist = top[1];
            if (currDist > dist[u]) {
                continue;
            }
            for (Edge e : graph.getNeighbors(u)) {
                int newDist = dist[u] + e.weight;
                if (newDist < dist[e.to]) {
                    dist[e.to] = newDist;
                    parent[e.to] = u;
                    pq.offer(new int[]{e.to, newDist});
                }
            }
        }
        return new ShortestPathResult(dist, parent, false);
    }

    /**
     * Computes single-source shortest paths using Bellman-Ford, supporting negative
     * edge weights and detecting reachable negative-weight cycles.
     *
     * <p>Time Complexity: O(V * E), Space Complexity: O(V)
     *
     * @param graph  weighted graph
     * @param source source vertex
     * @return {@link ShortestPathResult} with {@code hasNegativeCycle} flag
     */
    public static ShortestPathResult bellmanFord(AdjacencyListGraph graph, int source) {
        validateSource(graph, source);
        int v = graph.getVertices();
        int[] dist = new int[v];
        int[] parent = new int[v];
        Arrays.fill(dist, INF);
        Arrays.fill(parent, -1);
        dist[source] = 0;

        for (int iter = 0; iter < v - 1; iter++) {
            boolean updated = false;
            for (int u = 0; u < v; u++) {
                if (dist[u] == INF) {
                    continue;
                }
                for (Edge e : graph.getNeighbors(u)) {
                    if (dist[u] + e.weight < dist[e.to]) {
                        dist[e.to] = dist[u] + e.weight;
                        parent[e.to] = u;
                        updated = true;
                    }
                }
            }
            if (!updated) {
                break;
            }
        }

        boolean hasNegCycle = false;
        for (int u = 0; u < v && !hasNegCycle; u++) {
            if (dist[u] == INF) {
                continue;
            }
            for (Edge e : graph.getNeighbors(u)) {
                if (dist[u] + e.weight < dist[e.to]) {
                    hasNegCycle = true;
                    break;
                }
            }
        }
        return new ShortestPathResult(dist, parent, hasNegCycle);
    }

    /**
     * Computes All-Pairs Shortest Paths using Floyd-Warshall on a defensive clone
     * of {@code weightMatrix}.
     *
     * <p>Time Complexity: O(V^3), Space Complexity: O(V^2)
     *
     * @param weightMatrix {@code V x V} initial matrix ({@link #INF} for no edge)
     * @return {@code V x V} all-pairs shortest distance matrix
     */
    public static int[][] floydWarshall(int[][] weightMatrix) {
        if (weightMatrix == null || weightMatrix.length == 0) {
            throw new IllegalArgumentException("Weight matrix cannot be null or empty.");
        }
        int v = weightMatrix.length;
        int[][] dist = new int[v][v];
        for (int i = 0; i < v; i++) {
            if (weightMatrix[i] == null || weightMatrix[i].length != v) {
                throw new IllegalArgumentException("Weight matrix must be square (" + v + "x" + v + ").");
            }
            for (int j = 0; j < v; j++) {
                dist[i][j] = weightMatrix[i][j];
            }
        }

        for (int k = 0; k < v; k++) {
            for (int i = 0; i < v; i++) {
                if (dist[i][k] == INF) {
                    continue;
                }
                for (int j = 0; j < v; j++) {
                    if (dist[k][j] == INF) {
                        continue;
                    }
                    if (dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                    }
                }
            }
        }
        return dist;
    }

    /**
     * Checks whether any diagonal entry {@code dist[i][i] < 0}, indicating a negative cycle.
     *
     * <p>Time Complexity: O(V), Space Complexity: O(1)
     *
     * @param dist result matrix from {@link #floydWarshall(int[][])}
     * @return {@code true} if a negative cycle exists
     */
    public static boolean hasNegativeCycle(int[][] dist) {
        for (int i = 0; i < dist.length; i++) {
            if (dist[i][i] < 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prints an all-pairs distance matrix, formatting unreachable entries as {@code INF}.
     *
     * <p>Time Complexity: O(V^2), Space Complexity: O(1)
     *
     * @param dist distance matrix
     */
    public static void displayMatrix(int[][] dist) {
        int v = dist.length;
        System.out.print("       ");
        for (int j = 0; j < v; j++) {
            System.out.printf("%6d", j);
        }
        System.out.println();
        System.out.println("       " + "------".repeat(v));
        for (int i = 0; i < v; i++) {
            System.out.printf("  %2d | ", i);
            for (int j = 0; j < v; j++) {
                if (dist[i][j] >= INF / 2) {
                    System.out.printf("%6s", "INF");
                } else {
                    System.out.printf("%6d", dist[i][j]);
                }
            }
            System.out.println();
        }
    }

    private static void validateSource(AdjacencyListGraph graph, int source) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
        if (source < 0 || source >= graph.getVertices()) {
            throw new IndexOutOfBoundsException(
                    "Source vertex " + source + " out of bounds for [0, " + (graph.getVertices() - 1) + "].");
        }
    }

    private static void printSingleSourceResult(ShortestPathResult res, int source) {
        if (res.hasNegativeCycle) {
            System.out.println("  [!] Reachable negative-weight cycle detected! Shortest paths are undefined.");
            return;
        }
        for (int v = 0; v < res.distances.length; v++) {
            if (res.distances[v] >= INF / 2) {
                System.out.printf("  %d -> %d : Unreachable (INF)%n", source, v);
            } else {
                System.out.printf("  %d -> %d : dist=%3d, path=%s%n",
                        source, v, res.distances[v], res.reconstructPath(source, v));
            }
        }
    }

    /**
     * Interactive CLI sub-menu for {@link ShortestPathAlgorithms} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("SHORTEST PATH ALGORITHMS (com.dsa.graphs)");
            System.out.println("   1. Dijkstra's Algorithm (Non-Negative Weights)");
            System.out.println("   2. Bellman-Ford Algorithm (Negative Weights & Cycle Detection)");
            System.out.println("   3. Floyd-Warshall Algorithm (All-Pairs Shortest Path)");
            System.out.println("   4. Run Full Quick Demo");
            System.out.println("   5. View Full ShortestPathAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 5);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleDijkstra(scanner);
                    case 2 -> shouldPause = handleBellmanFord(scanner);
                    case 3 -> shouldPause = handleFloydWarshall(scanner);
                    case 4 -> runFullQuickDemo();
                    case 5 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException | IndexOutOfBoundsException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static boolean handleDijkstra(Scanner scanner) {
        MenuPrinter.printSubHeader("Dijkstra's Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "dijkstra");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createSamplePositiveGraph() : readWeightedGraph(scanner);
        int src = (mode == 1) ? 0 : InputHelper.readInt(scanner, "Enter source vertex: ");
        g.display();
        try {
            printSingleSourceResult(dijkstra(g, src), src);
        } catch (IllegalArgumentException ex) {
            System.out.println("  [!] " + ex.getMessage() + " Use Bellman-Ford instead.");
        }
        return true;
    }

    private static boolean handleBellmanFord(Scanner scanner) {
        MenuPrinter.printSubHeader("Bellman-Ford Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "bellmanFord");
            return true;
        }
        if (mode == 1) {
            AdjacencyListGraph negGraph = createSampleNegativeGraph();
            System.out.println("  1) Graph with negative edge (no cycle):");
            negGraph.display();
            printSingleSourceResult(bellmanFord(negGraph, 0), 0);

            AdjacencyListGraph cycleGraph = createSampleNegativeCycleGraph();
            System.out.println("\n  2) Graph with negative-weight cycle:");
            cycleGraph.display();
            printSingleSourceResult(bellmanFord(cycleGraph, 0), 0);
            return true;
        }
        AdjacencyListGraph g = readWeightedGraph(scanner);
        int src = InputHelper.readInt(scanner, "Enter source vertex: ");
        g.display();
        printSingleSourceResult(bellmanFord(g, src), src);
        return true;
    }

    private static boolean handleFloydWarshall(Scanner scanner) {
        MenuPrinter.printSubHeader("Floyd-Warshall Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "floydWarshall");
            return true;
        }
        int[][] matrix;
        if (mode == 1) {
            matrix = createSampleMatrix();
        } else {
            AdjacencyListGraph g = readWeightedGraph(scanner);
            int v = g.getVertices();
            matrix = new int[v][v];
            for (int i = 0; i < v; i++) {
                Arrays.fill(matrix[i], INF);
                matrix[i][i] = 0;
                for (Edge e : g.getNeighbors(i)) {
                    matrix[i][e.to] = e.weight;
                }
            }
        }
        int[][] allPairs = floydWarshall(matrix);
        displayMatrix(allPairs);
        System.out.println("  hasNegativeCycle = " + hasNegativeCycle(allPairs));
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Shortest Path Algorithms");

        System.out.println("1. Dijkstra's Algorithm (from vertex 0):");
        AdjacencyListGraph pos = createSamplePositiveGraph();
        pos.display();
        printSingleSourceResult(dijkstra(pos, 0), 0);

        System.out.println("\n2. Bellman-Ford (negative edge without cycle):");
        AdjacencyListGraph neg = createSampleNegativeGraph();
        printSingleSourceResult(bellmanFord(neg, 0), 0);

        System.out.println("\n3. Bellman-Ford (negative-weight cycle):");
        printSingleSourceResult(bellmanFord(createSampleNegativeCycleGraph(), 0), 0);

        System.out.println("\n4. Floyd-Warshall (All-Pairs Shortest Path Matrix):");
        int[][] allPairs = floydWarshall(createSampleMatrix());
        displayMatrix(allPairs);
        System.out.println("  hasNegativeCycle = " + hasNegativeCycle(allPairs));
    }

    private static AdjacencyListGraph readWeightedGraph(Scanner scanner) {
        int v = InputHelper.readIntInRange(scanner, "Enter vertices (1..30): ", 1, 30);
        int e = InputHelper.readIntInRange(scanner, "Enter edges (0..150): ", 0, 150);
        System.out.println("  [1] Undirected  [2] Directed");
        int dir = InputHelper.readIntInRange(scanner, "Choose type (1-2): ", 1, 2);
        AdjacencyListGraph g = new AdjacencyListGraph(v, dir == 2);
        for (int i = 0; i < e; i++) {
            int[] vals = InputHelper.readIntArray(scanner, "Edge " + (i + 1) + " (u v weight): ");
            if (vals.length < 3) {
                System.out.println("  [!] Enter 'u v weight'.");
                i--;
                continue;
            }
            g.addEdge(vals[0], vals[1], vals[2]);
        }
        return g;
    }

    private static AdjacencyListGraph createSamplePositiveGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(5, true);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(2, 1, 2);
        g.addEdge(1, 3, 1);
        g.addEdge(2, 3, 5);
        g.addEdge(3, 4, 3);
        return g;
    }

    private static AdjacencyListGraph createSampleNegativeGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, true);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 3, 7);
        g.addEdge(2, 1, -2);
        g.addEdge(3, 2, 1);
        return g;
    }

    private static AdjacencyListGraph createSampleNegativeCycleGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(3, true);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, -3);
        g.addEdge(2, 0, 1);
        return g;
    }

    private static int[][] createSampleMatrix() {
        return new int[][]{
                {0, 5, INF, 10},
                {INF, 0, 3, INF},
                {INF, INF, 0, 1},
                {INF, INF, INF, 0}
        };
    }
}

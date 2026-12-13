package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.disjointset.DisjointSet;
import com.dsa.graphs.AdjacencyListGraph.Edge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;

/**
 * Pure-Java Minimum Spanning Tree (MST) Algorithms: Kruskal's (using {@link DisjointSet})
 * and Prim's (using a priority queue) on undirected weighted graphs.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class MstAlgorithms {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/MstAlgorithms.java";

    /**
     * Undirected weighted edge {@code (u, v, weight)} comparable by {@code weight}.
     */
    public static class WeightedEdge implements Comparable<WeightedEdge> {
        public final int u;
        public final int v;
        public final int weight;

        public WeightedEdge(int u, int v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        @Override
        public int compareTo(WeightedEdge other) {
            return Integer.compare(this.weight, other.weight);
        }

        @Override
        public String toString() {
            return "(" + u + " - " + v + ", w=" + weight + ")";
        }
    }

    /**
     * Result container holding the selected MST/MSF edges, total weight, and connectivity flag.
     */
    public static class MstResult {
        public final List<WeightedEdge> edges;
        public final int totalWeight;
        public final boolean isConnected;

        public MstResult(List<WeightedEdge> edges, int totalWeight, boolean isConnected) {
            this.edges = edges;
            this.totalWeight = totalWeight;
            this.isConnected = isConnected;
        }
    }

    private MstAlgorithms() {
    }

    /**
     * Computes a Minimum Spanning Tree (or Minimum Spanning Forest if disconnected)
     * using Kruskal's algorithm with {@link DisjointSet}.
     *
     * <p>Time Complexity: O(E log E), Space Complexity: O(V + E)
     *
     * @param vertices number of vertices ({@code > 0})
     * @param edges    list of undirected weighted edges
     * @return {@link MstResult} containing selected edges, total weight, and connectivity
     */
    public static MstResult kruskalMst(int vertices, List<WeightedEdge> edges) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("Vertex count must be positive: " + vertices);
        }
        if (edges == null) {
            throw new IllegalArgumentException("Edges list cannot be null.");
        }

        List<WeightedEdge> sorted = new ArrayList<>(edges);
        Collections.sort(sorted);

        DisjointSet dsu = new DisjointSet(vertices);
        List<WeightedEdge> mstEdges = new ArrayList<>();
        int totalWeight = 0;

        for (WeightedEdge e : sorted) {
            if (dsu.unionByRank(e.u, e.v)) {
                mstEdges.add(e);
                totalWeight += e.weight;
                if (mstEdges.size() == vertices - 1) {
                    break;
                }
            }
        }
        boolean connected = (mstEdges.size() == vertices - 1);
        return new MstResult(mstEdges, totalWeight, connected);
    }

    /**
     * Computes a Minimum Spanning Tree starting from {@code start} using Prim's algorithm.
     * Requires an undirected {@link AdjacencyListGraph}.
     *
     * <p>Time Complexity: O((V + E) log V), Space Complexity: O(V + E)
     *
     * @param graph undirected weighted graph
     * @param start starting vertex
     * @return {@link MstResult} containing selected edges, total weight, and connectivity
     * @throws IllegalArgumentException if {@code graph} is null or directed
     */
    public static MstResult primMst(AdjacencyListGraph graph, int start) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
        if (graph.isDirected()) {
            throw new IllegalArgumentException("Prim's MST requires an undirected graph.");
        }
        int v = graph.getVertices();
        if (start < 0 || start >= v) {
            throw new IndexOutOfBoundsException("Start vertex " + start + " out of bounds for [0, " + (v - 1) + "].");
        }

        boolean[] inMst = new boolean[v];
        PriorityQueue<WeightedEdge> pq = new PriorityQueue<>();
        List<WeightedEdge> mstEdges = new ArrayList<>();
        int totalWeight = 0;

        inMst[start] = true;
        int visitedCount = 1;
        for (Edge e : graph.getNeighbors(start)) {
            pq.offer(new WeightedEdge(start, e.to, e.weight));
        }

        while (!pq.isEmpty() && mstEdges.size() < v - 1) {
            WeightedEdge minEdge = pq.poll();
            if (inMst[minEdge.v]) {
                continue;
            }
            inMst[minEdge.v] = true;
            visitedCount++;
            mstEdges.add(minEdge);
            totalWeight += minEdge.weight;

            for (Edge next : graph.getNeighbors(minEdge.v)) {
                if (!inMst[next.to]) {
                    pq.offer(new WeightedEdge(minEdge.v, next.to, next.weight));
                }
            }
        }

        boolean connected = (visitedCount == v);
        return new MstResult(mstEdges, totalWeight, connected);
    }

    private static void printMstResult(String label, MstResult res) {
        System.out.println("  " + label + ":");
        if (!res.isConnected) {
            System.out.println("  [!] Graph is disconnected (showing Minimum Spanning Forest / component tree).");
        }
        System.out.println("  Edges       : " + res.edges);
        System.out.println("  Total Weight: " + res.totalWeight);
    }

    /**
     * Interactive CLI sub-menu for {@link MstAlgorithms} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MINIMUM SPANNING TREE ALGORITHMS (com.dsa.graphs)");
            System.out.println("   1. Kruskal's Algorithm (Union-Find)");
            System.out.println("   2. Prim's Algorithm (Priority Queue)");
            System.out.println("   3. Run Full Quick Demo (Kruskal vs Prim)");
            System.out.println("   4. View Full MstAlgorithms.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 4);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleKruskal(scanner);
                    case 2 -> shouldPause = handlePrim(scanner);
                    case 3 -> runFullQuickDemo();
                    case 4 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private static boolean handleKruskal(Scanner scanner) {
        MenuPrinter.printSubHeader("Kruskal's MST Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "kruskalMst");
            return true;
        }
        if (mode == 1) {
            AdjacencyListGraph g = createSampleGraph();
            g.display();
            printMstResult("Kruskal's MST", kruskalMst(g.getVertices(), extractEdges(g)));
            return true;
        }
        AdjacencyListGraph g = readUndirectedGraph(scanner);
        g.display();
        printMstResult("Kruskal's MST", kruskalMst(g.getVertices(), extractEdges(g)));
        return true;
    }

    private static boolean handlePrim(Scanner scanner) {
        MenuPrinter.printSubHeader("Prim's MST Algorithm");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "primMst");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createSampleGraph() : readUndirectedGraph(scanner);
        int start = (mode == 1) ? 0 : InputHelper.readInt(scanner, "Enter start vertex: ");
        g.display();
        printMstResult("Prim's MST", primMst(g, start));
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Kruskal's vs Prim's MST");
        AdjacencyListGraph g = createSampleGraph();
        g.display();
        MstResult kruskal = kruskalMst(g.getVertices(), extractEdges(g));
        MstResult prim = primMst(g, 0);
        System.out.println();
        printMstResult("Kruskal's MST", kruskal);
        System.out.println();
        printMstResult("Prim's MST", prim);
        System.out.println("\n  Total Weights Match? " + (kruskal.totalWeight == prim.totalWeight));
    }

    private static List<WeightedEdge> extractEdges(AdjacencyListGraph g) {
        List<WeightedEdge> edges = new ArrayList<>();
        for (int u = 0; u < g.getVertices(); u++) {
            for (Edge e : g.getNeighbors(u)) {
                if (u < e.to) {
                    edges.add(new WeightedEdge(u, e.to, e.weight));
                }
            }
        }
        return edges;
    }

    private static AdjacencyListGraph readUndirectedGraph(Scanner scanner) {
        int v = InputHelper.readIntInRange(scanner, "Enter vertices (1..30): ", 1, 30);
        int e = InputHelper.readIntInRange(scanner, "Enter undirected edges (0..150): ", 0, 150);
        AdjacencyListGraph g = new AdjacencyListGraph(v, false);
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

    private static AdjacencyListGraph createSampleGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(5, false);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 3, 6);
        g.addEdge(1, 2, 3);
        g.addEdge(1, 3, 8);
        g.addEdge(1, 4, 5);
        g.addEdge(2, 4, 7);
        g.addEdge(3, 4, 9);
        return g;
    }
}

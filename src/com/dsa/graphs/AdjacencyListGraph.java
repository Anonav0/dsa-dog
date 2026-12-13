package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Pure-Java Adjacency List Graph representation supporting directed/undirected
 * and weighted/unweighted graphs. Reusable across Traversals, Shortest Paths,
 * MST, Connectivity, and Topological Sorting.
 */
public class AdjacencyListGraph {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/AdjacencyListGraph.java";

    /**
     * Weighted outgoing edge to vertex {@code to}.
     */
    public static class Edge {
        public final int to;
        public final int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    private final List<List<Edge>> adj;
    private final int vertices;
    private final boolean isDirected;

    /**
     * Constructs an empty Adjacency List graph with {@code vertices} nodes ({@code 0..vertices-1}).
     *
     * <p>Time Complexity: O(V), Space Complexity: O(V)
     *
     * @param vertices   number of vertices (must be {@code > 0})
     * @param isDirected {@code true} for directed, {@code false} for undirected
     * @throws IllegalArgumentException if {@code vertices <= 0}
     */
    public AdjacencyListGraph(int vertices, boolean isDirected) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("Vertex count must be positive: " + vertices);
        }
        this.vertices = vertices;
        this.isDirected = isDirected;
        this.adj = new ArrayList<>(vertices);
        for (int i = 0; i < vertices; i++) {
            this.adj.add(new ArrayList<>());
        }
    }

    /**
     * Adds an unweighted edge {@code (u, v)} with default weight {@code 1}.
     *
     * <p>Time Complexity: O(deg(u)), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     */
    public void addEdge(int u, int v) {
        addEdge(u, v, 1);
    }

    /**
     * Adds or updates edge {@code (u, v)} with {@code weight}. Mirrors {@code (v, u)}
     * when undirected and {@code u != v} (preventing duplicate self-loop entries).
     *
     * <p>Time Complexity: O(deg(u) + deg(v)), Space Complexity: O(1)
     *
     * @param u      source vertex
     * @param v      destination vertex
     * @param weight edge weight
     * @throws IndexOutOfBoundsException if {@code u} or {@code v} is invalid
     */
    public void addEdge(int u, int v, int weight) {
        validateVertex(u);
        validateVertex(v);
        upsertEdge(u, v, weight);
        if (!isDirected && u != v) {
            upsertEdge(v, u, weight);
        }
    }

    private void upsertEdge(int from, int to, int weight) {
        List<Edge> list = adj.get(from);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).to == to) {
                list.set(i, new Edge(to, weight));
                return;
            }
        }
        list.add(new Edge(to, weight));
    }

    /**
     * Removes edge {@code (u, v)} (and {@code (v, u)} if undirected and {@code u != v}).
     *
     * <p>Time Complexity: O(deg(u) + deg(v)), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     * @return {@code true} if an edge was removed, {@code false} otherwise
     */
    public boolean removeEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        boolean removed = removeSingleEdge(u, v);
        if (!isDirected && u != v) {
            removeSingleEdge(v, u);
        }
        return removed;
    }

    private boolean removeSingleEdge(int from, int to) {
        List<Edge> list = adj.get(from);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).to == to) {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether an edge {@code (u, v)} exists.
     *
     * <p>Time Complexity: O(deg(u)), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     * @return {@code true} if present
     */
    public boolean hasEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        for (Edge e : adj.get(u)) {
            if (e.to == v) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns an unmodifiable view of outgoing edges from vertex {@code u}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u source vertex
     * @return unmodifiable list of {@link Edge}
     */
    public List<Edge> getNeighbors(int u) {
        validateVertex(u);
        return Collections.unmodifiableList(adj.get(u));
    }

    /**
     * Returns the number of vertices.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return vertex count
     */
    public int getVertices() {
        return vertices;
    }

    /**
     * Returns {@code true} if the graph is directed.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @return {@code true} if directed
     */
    public boolean isDirected() {
        return isDirected;
    }

    /**
     * Prints each vertex and its outgoing edge list cleanly.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(1)
     */
    public void display() {
        for (int i = 0; i < vertices; i++) {
            StringBuilder sb = new StringBuilder("  ").append(i).append(" -> [");
            List<Edge> list = adj.get(i);
            for (int j = 0; j < list.size(); j++) {
                if (j > 0) {
                    sb.append(", ");
                }
                Edge e = list.get(j);
                sb.append(e.to).append(" (w=").append(e.weight).append(")");
            }
            sb.append("]");
            System.out.println(sb);
        }
    }

    private void validateVertex(int v) {
        if (v < 0 || v >= vertices) {
            throw new IndexOutOfBoundsException(
                    "Vertex " + v + " out of bounds for range [0, " + (vertices - 1) + "].");
        }
    }

    /**
     * Interactive CLI sub-menu for {@link AdjacencyListGraph} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        AdjacencyListGraph graph = createSampleGraph();

        while (true) {
            MenuPrinter.printHeader("ADJACENCY LIST GRAPH ("
                    + (graph.isDirected ? "Directed" : "Undirected") + ", V=" + graph.vertices + ")");
            graph.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Add Edge");
            System.out.println("   2. Remove Edge");
            System.out.println("   3. Check Edge");
            System.out.println("   4. Create New Graph (Vertices & Directed/Undirected)");
            System.out.println("   5. View Full AdjacencyListGraph.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 5);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "addEdge");
                        } else if (mode == 1) {
                            AdjacencyListGraph demo = createSampleGraph();
                            demo.addEdge(1, 3, 7);
                            demo.display();
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter u: ");
                            int v = InputHelper.readInt(scanner, "Enter v: ");
                            int w = InputHelper.readInt(scanner, "Enter weight: ");
                            graph.addEdge(u, v, w);
                            graph.display();
                        }
                    }
                    case 2 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "removeEdge");
                        } else if (mode == 1) {
                            AdjacencyListGraph demo = createSampleGraph();
                            System.out.println("  removeEdge(0, 1) -> " + demo.removeEdge(0, 1));
                            demo.display();
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter u: ");
                            int v = InputHelper.readInt(scanner, "Enter v: ");
                            System.out.println(graph.removeEdge(u, v) ? "  Edge removed." : "  Edge did not exist.");
                            graph.display();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "hasEdge");
                        } else if (mode == 1) {
                            AdjacencyListGraph demo = createSampleGraph();
                            System.out.println("  hasEdge(0, 2)=" + demo.hasEdge(0, 2)
                                    + ", hasEdge(1, 3)=" + demo.hasEdge(1, 3));
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter u: ");
                            int v = InputHelper.readInt(scanner, "Enter v: ");
                            System.out.println("  hasEdge(" + u + ", " + v + ") = " + graph.hasEdge(u, v));
                        }
                    }
                    case 4 -> {
                        int vCount = InputHelper.readInt(scanner, "Enter number of vertices (> 0): ");
                        System.out.println("  [1] Undirected  [2] Directed");
                        int dir = InputHelper.readIntInRange(scanner, "Choose type (1-2): ", 1, 2);
                        graph = new AdjacencyListGraph(vCount, dir == 2);
                        System.out.println("  Created new graph.");
                    }
                    case 5 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IndexOutOfBoundsException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static AdjacencyListGraph createSampleGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(4, false);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(2, 3, 5);
        return g;
    }
}

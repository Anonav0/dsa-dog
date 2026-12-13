package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Pure-Java Adjacency Matrix Graph representation supporting directed/undirected
 * and weighted/unweighted graphs ({@code 0} denotes no edge). Includes an interactive
 * {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class AdjacencyMatrixGraph {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/AdjacencyMatrixGraph.java";

    private final int[][] matrix;
    private final int vertices;
    private final boolean isDirected;

    /**
     * Constructs an empty graph with {@code vertices} nodes ({@code 0..vertices-1}).
     *
     * <p>Time Complexity: O(V^2), Space Complexity: O(V^2)
     *
     * @param vertices   number of vertices (must be {@code > 0})
     * @param isDirected {@code true} for directed, {@code false} for undirected
     * @throws IllegalArgumentException if {@code vertices <= 0}
     */
    public AdjacencyMatrixGraph(int vertices, boolean isDirected) {
        if (vertices <= 0) {
            throw new IllegalArgumentException("Vertex count must be positive: " + vertices);
        }
        this.vertices = vertices;
        this.isDirected = isDirected;
        this.matrix = new int[vertices][vertices];
    }

    /**
     * Adds an unweighted edge {@code (u, v)} with default weight {@code 1}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     */
    public void addEdge(int u, int v) {
        addEdge(u, v, 1);
    }

    /**
     * Adds or updates edge {@code (u, v)} with {@code weight}. Mirrors {@code (v, u)} if undirected.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u      source vertex
     * @param v      destination vertex
     * @param weight edge weight
     * @throws IndexOutOfBoundsException if {@code u} or {@code v} is invalid
     */
    public void addEdge(int u, int v, int weight) {
        validateVertex(u);
        validateVertex(v);
        matrix[u][v] = weight;
        if (!isDirected) {
            matrix[v][u] = weight;
        }
    }

    /**
     * Removes edge {@code (u, v)} by resetting its weight to {@code 0}.
     * Mirrors {@code (v, u)} if undirected.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     * @return {@code true} if an edge existed and was removed, {@code false} otherwise
     * @throws IndexOutOfBoundsException if {@code u} or {@code v} is invalid
     */
    public boolean removeEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        boolean existed = matrix[u][v] != 0;
        matrix[u][v] = 0;
        if (!isDirected) {
            matrix[v][u] = 0;
        }
        return existed;
    }

    /**
     * Returns {@code true} if an edge exists from {@code u} to {@code v}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     * @return {@code true} if {@code matrix[u][v] != 0}
     */
    public boolean hasEdge(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return matrix[u][v] != 0;
    }

    /**
     * Returns the weight of edge {@code (u, v)} ({@code 0} if no edge).
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     *
     * @param u source vertex
     * @param v destination vertex
     * @return edge weight
     */
    public int getWeight(int u, int v) {
        validateVertex(u);
        validateVertex(v);
        return matrix[u][v];
    }

    /**
     * Returns the number of vertices in the graph.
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
     * Returns a defensive copy of the adjacency matrix.
     *
     * <p>Time Complexity: O(V^2), Space Complexity: O(V^2)
     *
     * @return copied {@code V x V} matrix
     */
    public int[][] getMatrix() {
        int[][] copy = new int[vertices][vertices];
        for (int i = 0; i < vertices; i++) {
            for (int j = 0; j < vertices; j++) {
                copy[i][j] = matrix[i][j];
            }
        }
        return copy;
    }

    /**
     * Prints a formatted adjacency matrix with vertex row/column headers.
     *
     * <p>Time Complexity: O(V^2), Space Complexity: O(1)
     */
    public void display() {
        System.out.print("      ");
        for (int j = 0; j < vertices; j++) {
            System.out.printf("%4d", j);
        }
        System.out.println();
        System.out.println("      " + "----".repeat(vertices));
        for (int i = 0; i < vertices; i++) {
            System.out.printf("  %2d |", i);
            for (int j = 0; j < vertices; j++) {
                System.out.printf("%4d", matrix[i][j]);
            }
            System.out.println();
        }
    }

    private void validateVertex(int v) {
        if (v < 0 || v >= vertices) {
            throw new IndexOutOfBoundsException(
                    "Vertex " + v + " out of bounds for range [0, " + (vertices - 1) + "].");
        }
    }

    /**
     * Interactive CLI sub-menu for {@link AdjacencyMatrixGraph} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        AdjacencyMatrixGraph graph = createSampleGraph();

        while (true) {
            MenuPrinter.printHeader("ADJACENCY MATRIX GRAPH ("
                    + (graph.isDirected ? "Directed" : "Undirected") + ", V=" + graph.vertices + ")");
            graph.display();
            MenuPrinter.printDivider();
            System.out.println("   1. Add Edge");
            System.out.println("   2. Remove Edge");
            System.out.println("   3. Check Edge / Get Weight");
            System.out.println("   4. Create New Graph (Vertices & Directed/Undirected)");
            System.out.println("   5. View Full AdjacencyMatrixGraph.java Source");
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
                            AdjacencyMatrixGraph demo = createSampleGraph();
                            demo.addEdge(1, 3, 9);
                            demo.display();
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter source vertex u: ");
                            int v = InputHelper.readInt(scanner, "Enter destination vertex v: ");
                            int w = InputHelper.readInt(scanner, "Enter weight (e.g. 1): ");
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
                            AdjacencyMatrixGraph demo = createSampleGraph();
                            System.out.println("  removeEdge(0, 1) -> " + demo.removeEdge(0, 1));
                            demo.display();
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter source vertex u: ");
                            int v = InputHelper.readInt(scanner, "Enter destination vertex v: ");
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
                            CodeViewer.viewMethod(SOURCE_PATH, "getWeight");
                        } else if (mode == 1) {
                            AdjacencyMatrixGraph demo = createSampleGraph();
                            System.out.println("  hasEdge(0, 2)=" + demo.hasEdge(0, 2)
                                    + ", weight=" + demo.getWeight(0, 2));
                        } else {
                            int u = InputHelper.readInt(scanner, "Enter u: ");
                            int v = InputHelper.readInt(scanner, "Enter v: ");
                            System.out.println("  hasEdge=" + graph.hasEdge(u, v) + ", weight=" + graph.getWeight(u, v));
                        }
                    }
                    case 4 -> {
                        int vCount = InputHelper.readInt(scanner, "Enter number of vertices (> 0): ");
                        System.out.println("  [1] Undirected  [2] Directed");
                        int dir = InputHelper.readIntInRange(scanner, "Choose type (1-2): ", 1, 2);
                        graph = new AdjacencyMatrixGraph(vCount, dir == 2);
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

    private static AdjacencyMatrixGraph createSampleGraph() {
        AdjacencyMatrixGraph g = new AdjacencyMatrixGraph(4, false);
        g.addEdge(0, 1, 4);
        g.addEdge(0, 2, 1);
        g.addEdge(1, 2, 2);
        g.addEdge(2, 3, 5);
        return g;
    }
}

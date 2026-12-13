package com.dsa.graphs;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;
import com.dsa.graphs.AdjacencyListGraph.Edge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Pure-Java Graph Traversal algorithms (BFS, Recursive DFS, Iterative DFS,
 * and All-Components traversal) operating on {@link AdjacencyListGraph}.
 * Includes an interactive {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public final class GraphTraversals {

    private static final String SOURCE_PATH = "src/com/dsa/graphs/GraphTraversals.java";

    private GraphTraversals() {
    }

    /**
     * Performs Breadth-First Search (BFS) starting from {@code start}.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph target graph
     * @param start starting vertex
     * @return BFS visitation order
     */
    public static List<Integer> bfs(AdjacencyListGraph graph, int start) {
        validateStart(graph, start);
        boolean[] visited = new boolean[graph.getVertices()];
        List<Integer> order = new ArrayList<>();
        bfsFrom(graph, start, visited, order);
        return order;
    }

    private static void bfsFrom(AdjacencyListGraph graph, int start, boolean[] visited, List<Integer> order) {
        Queue<Integer> queue = new ArrayDeque<>();
        visited[start] = true;
        queue.offer(start);

        while (!queue.isEmpty()) {
            int u = queue.poll();
            order.add(u);
            for (Edge e : graph.getNeighbors(u)) {
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    queue.offer(e.to);
                }
            }
        }
    }

    /**
     * Performs recursive Depth-First Search (DFS) starting from {@code start}.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V) recursion stack
     *
     * @param graph target graph
     * @param start starting vertex
     * @return DFS visitation order
     */
    public static List<Integer> dfsRecursive(AdjacencyListGraph graph, int start) {
        validateStart(graph, start);
        boolean[] visited = new boolean[graph.getVertices()];
        List<Integer> order = new ArrayList<>();
        dfsRec(graph, start, visited, order);
        return order;
    }

    private static void dfsRec(AdjacencyListGraph graph, int u, boolean[] visited, List<Integer> order) {
        visited[u] = true;
        order.add(u);
        for (Edge e : graph.getNeighbors(u)) {
            if (!visited[e.to]) {
                dfsRec(graph, e.to, visited, order);
            }
        }
    }

    /**
     * Performs iterative Depth-First Search (DFS) using an explicit stack.
     * Neighbors are pushed in reverse order so the output matches recursive DFS.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph target graph
     * @param start starting vertex
     * @return iterative DFS visitation order
     */
    public static List<Integer> dfsIterative(AdjacencyListGraph graph, int start) {
        validateStart(graph, start);
        boolean[] visited = new boolean[graph.getVertices()];
        List<Integer> order = new ArrayList<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(start);

        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (visited[u]) {
                continue;
            }
            visited[u] = true;
            order.add(u);

            List<Edge> neighbors = graph.getNeighbors(u);
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                int v = neighbors.get(i).to;
                if (!visited[v]) {
                    stack.push(v);
                }
            }
        }
        return order;
    }

    /**
     * Traverses all connected components in {@code graph} using BFS.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph target graph (may be disconnected)
     * @return list of component traversal lists
     */
    public static List<List<Integer>> bfsAllComponents(AdjacencyListGraph graph) {
        validateGraph(graph);
        int vCount = graph.getVertices();
        boolean[] visited = new boolean[vCount];
        List<List<Integer>> components = new ArrayList<>();

        for (int v = 0; v < vCount; v++) {
            if (!visited[v]) {
                List<Integer> comp = new ArrayList<>();
                bfsFrom(graph, v, visited, comp);
                components.add(comp);
            }
        }
        return components;
    }

    /**
     * Traverses all connected components in {@code graph} using DFS.
     *
     * <p>Time Complexity: O(V + E), Space Complexity: O(V)
     *
     * @param graph target graph (may be disconnected)
     * @return list of component traversal lists
     */
    public static List<List<Integer>> dfsAllComponents(AdjacencyListGraph graph) {
        validateGraph(graph);
        int vCount = graph.getVertices();
        boolean[] visited = new boolean[vCount];
        List<List<Integer>> components = new ArrayList<>();

        for (int v = 0; v < vCount; v++) {
            if (!visited[v]) {
                List<Integer> comp = new ArrayList<>();
                dfsRec(graph, v, visited, comp);
                components.add(comp);
            }
        }
        return components;
    }

    private static void validateGraph(AdjacencyListGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Graph cannot be null.");
        }
    }

    private static void validateStart(AdjacencyListGraph graph, int start) {
        validateGraph(graph);
        if (start < 0 || start >= graph.getVertices()) {
            throw new IndexOutOfBoundsException(
                    "Start vertex " + start + " out of bounds for [0, " + (graph.getVertices() - 1) + "].");
        }
    }

    /**
     * Interactive CLI sub-menu for {@link GraphTraversals} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("GRAPH TRAVERSALS — BFS & DFS (com.dsa.graphs)");
            System.out.println("   1. Breadth-First Search (BFS)");
            System.out.println("   2. Depth-First Search (DFS — Recursive)");
            System.out.println("   3. Depth-First Search (DFS — Iterative)");
            System.out.println("   4. Traverse All Components (Disconnected Graph)");
            System.out.println("   5. Run Full Quick Demo");
            System.out.println("   6. View Full GraphTraversals.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = runSingleTraversal(scanner, "Breadth-First Search (BFS)", "bfs", 1);
                    case 2 -> shouldPause = runSingleTraversal(scanner, "DFS (Recursive)", "dfsRecursive", 2);
                    case 3 -> shouldPause = runSingleTraversal(scanner, "DFS (Iterative)", "dfsIterative", 3);
                    case 4 -> shouldPause = runAllComponentsMenu(scanner);
                    case 5 -> runFullQuickDemo();
                    case 6 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private static boolean runSingleTraversal(Scanner scanner, String title, String methodName, int type) {
        MenuPrinter.printSubHeader(title);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, methodName);
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createSampleGraph() : readCustomGraph(scanner);
        int start = (mode == 1) ? 0 : InputHelper.readInt(scanner, "Enter start vertex (0.." + (g.getVertices() - 1) + "): ");
        g.display();
        List<Integer> order = switch (type) {
            case 1 -> bfs(g, start);
            case 2 -> dfsRecursive(g, start);
            default -> dfsIterative(g, start);
        };
        System.out.println("  Order from " + start + ": " + order);
        return true;
    }

    private static boolean runAllComponentsMenu(Scanner scanner) {
        MenuPrinter.printSubHeader("Traverse All Components");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "bfsAllComponents");
            CodeViewer.viewMethod(SOURCE_PATH, "dfsAllComponents");
            return true;
        }
        AdjacencyListGraph g = (mode == 1) ? createSampleGraph() : readCustomGraph(scanner);
        g.display();
        System.out.println("  BFS Components: " + bfsAllComponents(g));
        System.out.println("  DFS Components: " + dfsAllComponents(g));
        return true;
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Graph Traversals (with Disconnected Component)");
        AdjacencyListGraph g = createSampleGraph();
        g.display();
        System.out.println("\n  BFS from 0           : " + bfs(g, 0));
        System.out.println("  DFS Recursive from 0 : " + dfsRecursive(g, 0));
        System.out.println("  DFS Iterative from 0 : " + dfsIterative(g, 0));
        System.out.println("  BFS All Components   : " + bfsAllComponents(g));
        System.out.println("  DFS All Components   : " + dfsAllComponents(g));
    }

    private static AdjacencyListGraph readCustomGraph(Scanner scanner) {
        int v = InputHelper.readIntInRange(scanner, "Enter number of vertices (1..50): ", 1, 50);
        int e = InputHelper.readIntInRange(scanner, "Enter number of edges (0..200): ", 0, 200);
        System.out.println("  [1] Undirected  [2] Directed");
        int dir = InputHelper.readIntInRange(scanner, "Choose type (1-2): ", 1, 2);
        AdjacencyListGraph g = new AdjacencyListGraph(v, dir == 2);
        for (int i = 0; i < e; i++) {
            int[] pair = InputHelper.readIntArray(scanner, "Edge " + (i + 1) + " (u v): ");
            if (pair.length < 2) {
                System.out.println("  [!] Need two vertices 'u v'. Try again.");
                i--;
                continue;
            }
            g.addEdge(pair[0], pair[1]);
        }
        return g;
    }

    private static AdjacencyListGraph createSampleGraph() {
        AdjacencyListGraph g = new AdjacencyListGraph(7, false);
        g.addEdge(0, 1);
        g.addEdge(0, 2);
        g.addEdge(1, 3);
        g.addEdge(1, 4);
        g.addEdge(2, 4);
        // Second disconnected component: 5 - 6
        g.addEdge(5, 6);
        return g;
    }
}

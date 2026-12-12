package com.dsa.trees;

import com.dsa.core.CodeViewer;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Pure-Java Ternary Search Tree (TST) implementation built from scratch.
 * Supports insertion, exact search, recursive deletion with pruning,
 * prefix autocomplete, and {@link #runMenu(Scanner)} wired to {@link CodeViewer}.
 */
public class TernarySearchTree {

    private static final String SOURCE_PATH = "src/com/dsa/trees/TernarySearchTree.java";

    private static class Node {
        final char data;
        boolean isEndOfWord;
        Node left;
        Node eq;
        Node right;

        Node(char data) {
            this.data = data;
        }
    }

    private Node root;

    /**
     * Constructs an empty {@code TernarySearchTree}.
     *
     * <p>Time Complexity: O(1), Space Complexity: O(1)
     */
    public TernarySearchTree() {
        this.root = null;
    }

    /**
     * Inserts {@code word} character-by-character into the TST.
     *
     * <p>Time Complexity: O(L) average, O(L + h) worst; Space Complexity: O(L)
     *
     * @param word non-empty string
     * @throws IllegalArgumentException if {@code word} is null or blank
     */
    public void insert(String word) {
        String clean = validate(word);
        root = insertRec(root, clean, 0);
    }

    private Node insertRec(Node node, String word, int idx) {
        char c = word.charAt(idx);
        if (node == null) {
            node = new Node(c);
        }
        if (c < node.data) {
            node.left = insertRec(node.left, word, idx);
        } else if (c > node.data) {
            node.right = insertRec(node.right, word, idx);
        } else {
            if (idx + 1 < word.length()) {
                node.eq = insertRec(node.eq, word, idx + 1);
            } else {
                node.isEndOfWord = true;
            }
        }
        return node;
    }

    /**
     * Returns {@code true} if {@code word} exists in the TST with {@code isEndOfWord == true}.
     *
     * <p>Time Complexity: O(L) average, Space Complexity: O(1)
     *
     * @param word word to search
     * @return {@code true} if present
     * @throws IllegalArgumentException if {@code word} is null or blank
     */
    public boolean search(String word) {
        String clean = validate(word);
        Node node = findNode(clean);
        return node != null && node.isEndOfWord;
    }

    /**
     * Unmarks {@code isEndOfWord} for {@code word} and prunes now-empty leaf nodes
     * recursively on the unwind path.
     *
     * <p>Time Complexity: O(L) average, Space Complexity: O(L) recursion stack
     *
     * @param word word to delete
     * @return {@code true} if found and deleted, {@code false} otherwise
     * @throws IllegalArgumentException if {@code word} is null or blank
     */
    public boolean delete(String word) {
        String clean = validate(word);
        if (!search(clean)) {
            return false;
        }
        root = deleteRec(root, clean, 0);
        return true;
    }

    private Node deleteRec(Node node, String word, int idx) {
        if (node == null) {
            return null;
        }
        char c = word.charAt(idx);
        if (c < node.data) {
            node.left = deleteRec(node.left, word, idx);
        } else if (c > node.data) {
            node.right = deleteRec(node.right, word, idx);
        } else {
            if (idx + 1 < word.length()) {
                node.eq = deleteRec(node.eq, word, idx + 1);
            } else {
                node.isEndOfWord = false;
            }
        }
        if (!node.isEndOfWord && node.left == null && node.eq == null && node.right == null) {
            return null;
        }
        return node;
    }

    /**
     * Navigates to the node matching {@code prefix} and collects all matching words via DFS.
     *
     * <p>Time Complexity: O(P + K) where {@code K} is matching characters; Space Complexity: O(K)
     *
     * @param prefix non-empty prefix string
     * @return lexicographically sorted list of matching words
     * @throws IllegalArgumentException if {@code prefix} is null or blank
     */
    public List<String> prefixSearch(String prefix) {
        String clean = validate(prefix);
        List<String> results = new ArrayList<>();
        Node node = findNode(clean);
        if (node == null) {
            return results;
        }
        if (node.isEndOfWord) {
            results.add(clean);
        }
        collectWords(node.eq, new StringBuilder(clean), results);
        return results;
    }

    /**
     * Prints all stored words in lexicographical order.
     *
     * <p>Time Complexity: O(N * L), Space Complexity: O(L)
     */
    public void displayAll() {
        List<String> words = new ArrayList<>();
        collectWords(root, new StringBuilder(), words);
        if (words.isEmpty()) {
            System.out.println("  TST is empty.");
            return;
        }
        System.out.println("  Words: " + words);
    }

    private Node findNode(String key) {
        Node curr = root;
        int idx = 0;
        while (curr != null) {
            char c = key.charAt(idx);
            if (c < curr.data) {
                curr = curr.left;
            } else if (c > curr.data) {
                curr = curr.right;
            } else {
                if (idx == key.length() - 1) {
                    return curr;
                }
                curr = curr.eq;
                idx++;
            }
        }
        return null;
    }

    private void collectWords(Node node, StringBuilder path, List<String> results) {
        if (node == null) {
            return;
        }
        collectWords(node.left, path, results);

        path.append(node.data);
        if (node.isEndOfWord) {
            results.add(path.toString());
        }
        collectWords(node.eq, path, results);
        path.deleteCharAt(path.length() - 1);

        collectWords(node.right, path, results);
    }

    private static String validate(String word) {
        if (word == null || word.trim().isEmpty()) {
            throw new IllegalArgumentException("Word cannot be null or empty.");
        }
        return word.trim();
    }

    /**
     * Interactive CLI sub-menu for {@link TernarySearchTree} wired to {@link CodeViewer}.
     *
     * @param scanner shared console scanner
     */
    public static void runMenu(Scanner scanner) {
        TernarySearchTree tst = createSampleTst();

        while (true) {
            MenuPrinter.printHeader("TERNARY SEARCH TREE (com.dsa.trees)");
            tst.displayAll();
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Insert Word");
            System.out.println("   3. Search Word");
            System.out.println("   4. Delete Word");
            System.out.println("   5. Prefix Search");
            System.out.println("   6. View Full TernarySearchTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 6);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo();
                    case 2 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "insert");
                        } else if (mode == 1) {
                            createSampleTst().displayAll();
                        } else {
                            tst.insert(InputHelper.readString(scanner, "Enter word to insert: "));
                            tst.displayAll();
                        }
                    }
                    case 3 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "search");
                        } else if (mode == 1) {
                            TernarySearchTree demo = createSampleTst();
                            System.out.println("  search(\"cat\") -> " + demo.search("cat")
                                    + ", search(\"ca\") -> " + demo.search("ca"));
                        } else {
                            String w = InputHelper.readString(scanner, "Enter word to search: ");
                            System.out.println("  search(\"" + w + "\") -> " + tst.search(w));
                        }
                    }
                    case 4 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "delete");
                        } else if (mode == 1) {
                            TernarySearchTree demo = createSampleTst();
                            System.out.println("  delete(\"cat\") -> " + demo.delete("cat"));
                            System.out.println("  search(\"cats\") -> " + demo.search("cats"));
                            demo.displayAll();
                        } else {
                            String w = InputHelper.readString(scanner, "Enter word to delete: ");
                            System.out.println(tst.delete(w) ? "  Deleted \"" + w + "\"." : "  Not found.");
                            tst.displayAll();
                        }
                    }
                    case 5 -> {
                        int mode = InputHelper.askMode(scanner);
                        if (mode == 0) {
                            shouldPause = false;
                        } else if (mode == 3) {
                            CodeViewer.viewMethod(SOURCE_PATH, "prefixSearch");
                        } else if (mode == 1) {
                            System.out.println("  prefixSearch(\"ca\") -> " + createSampleTst().prefixSearch("ca"));
                        } else {
                            String p = InputHelper.readString(scanner, "Enter prefix: ");
                            System.out.println("  prefixSearch(\"" + p + "\") -> " + tst.prefixSearch(p));
                        }
                    }
                    case 6 -> CodeViewer.viewFile(SOURCE_PATH);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private static void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Ternary Search Tree");
        TernarySearchTree demo = createSampleTst();
        demo.displayAll();
        System.out.println("  search(\"cat\")=" + demo.search("cat") + ", search(\"cap\")=" + demo.search("cap"));
        System.out.println("  prefixSearch(\"ca\")=" + demo.prefixSearch("ca"));
        System.out.println("  delete(\"cat\")=" + demo.delete("cat")
                + " -> search(\"cat\")=" + demo.search("cat")
                + ", search(\"cats\")=" + demo.search("cats"));
        demo.displayAll();
    }

    private static TernarySearchTree createSampleTst() {
        TernarySearchTree t = new TernarySearchTree();
        for (String w : new String[]{"cat", "cats", "up", "bug", "cap"}) {
            t.insert(w);
        }
        return t;
    }
}

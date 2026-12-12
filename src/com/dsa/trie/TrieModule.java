package com.dsa.trie;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive CLI module for Topic 10: Trie (Prefix Tree) with Tri-Mode
 * execution and live {@link CodeViewer} integration.
 */
public class TrieModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/trie/Trie.java";

    @Override
    public String getName() {
        return "Trie (Prefix Tree)";
    }

    @Override
    public void run(Scanner scanner) {
        Trie trie = createSampleTrie();

        while (true) {
            MenuPrinter.printHeader("MODULE 10: TRIE / PREFIX TREE (com.dsa.trie)");
            System.out.println("  Current Trie Contents:");
            trie.displayAllWords();
            MenuPrinter.printDivider();
            System.out.println("   1. Insert Word");
            System.out.println("   2. Search Word");
            System.out.println("   3. Prefix Search (with Autocomplete Suggestions)");
            System.out.println("   4. Delete Word");
            System.out.println("   5. Find Count of a Word");
            System.out.println("   6. Longest Common Prefix");
            System.out.println("   7. Run Full Quick Demo");
            System.out.println("   8. View Full Trie.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 8);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleInsert(scanner, trie);
                    case 2 -> shouldPause = handleSearch(scanner, trie);
                    case 3 -> shouldPause = handlePrefixSearch(scanner, trie);
                    case 4 -> shouldPause = handleDelete(scanner, trie);
                    case 5 -> shouldPause = handleCount(scanner, trie);
                    case 6 -> shouldPause = handleLcp(scanner, trie);
                    case 7 -> runFullQuickDemo();
                    case 8 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private boolean handleInsert(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Insert Word");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "insert");
            return true;
        }
        if (mode == 1) {
            Trie demo = new Trie();
            demo.insert("apple");
            demo.insert("app");
            demo.insert("apple");
            demo.displayAllWords();
            return true;
        }
        String word = InputHelper.readString(scanner, "Enter word (a-z): ");
        trie.insert(word);
        System.out.println("  Inserted '" + word.trim().toLowerCase() + "' (count=" + trie.countWord(word) + ").");
        return true;
    }

    private boolean handleSearch(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Search Word");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "search");
            return true;
        }
        if (mode == 1) {
            Trie demo = createSampleTrie();
            System.out.println("  search(\"flow\")   -> " + demo.search("flow"));
            System.out.println("  search(\"flo\")    -> " + demo.search("flo"));
            System.out.println("  search(\"flight\") -> " + demo.search("flight"));
            return true;
        }
        String word = InputHelper.readString(scanner, "Enter word to search: ");
        System.out.println("  search(\"" + word.trim().toLowerCase() + "\") -> " + trie.search(word));
        return true;
    }

    private boolean handlePrefixSearch(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Prefix Search & Autocomplete");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "startsWith");
            CodeViewer.viewMethod(SOURCE_PATH, "getWordsWithPrefix");
            return true;
        }
        if (mode == 1) {
            Trie demo = createSampleTrie();
            System.out.println("  startsWith(\"fl\") -> " + demo.startsWith("fl"));
            System.out.println("  Suggestions for \"fl\": " + demo.getWordsWithPrefix("fl"));
            System.out.println("  startsWith(\"zz\") -> " + demo.startsWith("zz"));
            return true;
        }
        String prefix = InputHelper.readString(scanner, "Enter prefix (a-z): ");
        boolean exists = trie.startsWith(prefix);
        List<String> matches = trie.getWordsWithPrefix(prefix);
        System.out.println("  startsWith(\"" + prefix.trim().toLowerCase() + "\") -> " + exists);
        System.out.println("  Autocomplete matches: " + matches);
        return true;
    }

    private boolean handleDelete(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Delete Word");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "delete");
            return true;
        }
        if (mode == 1) {
            Trie demo = createSampleTrie();
            System.out.println("  Before delete(\"flow\"): count(\"flow\")=" + demo.countWord("flow"));
            System.out.println("  delete(\"flow\") -> " + demo.delete("flow"));
            System.out.println("  After 1st delete: count(\"flow\")=" + demo.countWord("flow")
                    + ", search(\"flower\")=" + demo.search("flower"));
            System.out.println("  delete(\"flow\") -> " + demo.delete("flow"));
            System.out.println("  After 2nd delete: search(\"flow\")=" + demo.search("flow")
                    + ", search(\"flower\")=" + demo.search("flower"));
            return true;
        }
        String word = InputHelper.readString(scanner, "Enter word to delete: ");
        boolean removed = trie.delete(word);
        System.out.println(removed
                ? "  Deleted one occurrence of '" + word.trim().toLowerCase() + "'."
                : "  Word not found in Trie.");
        return true;
    }

    private boolean handleCount(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Find Word Count");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "countWord");
            return true;
        }
        if (mode == 1) {
            Trie demo = createSampleTrie();
            System.out.println("  countWord(\"flow\")   -> " + demo.countWord("flow"));
            System.out.println("  countWord(\"flower\") -> " + demo.countWord("flower"));
            System.out.println("  countWord(\"ghost\")  -> " + demo.countWord("ghost"));
            return true;
        }
        String word = InputHelper.readString(scanner, "Enter word: ");
        System.out.println("  countWord(\"" + word.trim().toLowerCase() + "\") -> " + trie.countWord(word));
        return true;
    }

    private boolean handleLcp(Scanner scanner, Trie trie) {
        MenuPrinter.printSubHeader("Longest Common Prefix");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "longestCommonPrefix");
            return true;
        }
        if (mode == 1) {
            Trie demo = createSampleTrie();
            System.out.println("  Words: flower, flow, flight");
            System.out.println("  longestCommonPrefix() -> \"" + demo.longestCommonPrefix() + "\"");
            return true;
        }
        System.out.println("  longestCommonPrefix() of current Trie -> \"" + trie.longestCommonPrefix() + "\"");
        return true;
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Trie (Prefix Tree)");
        Trie demo = createSampleTrie();
        System.out.println("1. Inserted: \"flower\", \"flow\", \"flight\", \"flow\"");
        demo.displayAllWords();

        System.out.println("\n2. Search & Counts:");
        System.out.println("   search(\"flow\")=" + demo.search("flow") + ", count(\"flow\")=" + demo.countWord("flow"));
        System.out.println("   search(\"flo\")=" + demo.search("flo") + ", startsWith(\"fl\")=" + demo.startsWith("fl"));
        System.out.println("   Autocomplete(\"fl\"): " + demo.getWordsWithPrefix("fl"));

        System.out.println("\n3. Longest Common Prefix:");
        System.out.println("   longestCommonPrefix() -> \"" + demo.longestCommonPrefix() + "\"");

        System.out.println("\n4. Delete one copy of \"flow\" and verify:");
        System.out.println("   delete(\"flow\") -> " + demo.delete("flow"));
        System.out.println("   count(\"flow\")=" + demo.countWord("flow")
                + ", search(\"flow\")=" + demo.search("flow")
                + ", search(\"flower\")=" + demo.search("flower"));
    }

    private static Trie createSampleTrie() {
        Trie t = new Trie();
        t.insert("flower");
        t.insert("flow");
        t.insert("flight");
        t.insert("flow");
        return t;
    }
}

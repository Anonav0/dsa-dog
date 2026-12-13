package com.dsa.suffixtree;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;

/**
 * Interactive CLI module for Topic 9: Suffix Tree (Ukkonen's Algorithm) with
 * Tri-Mode execution and live {@link CodeViewer} integration.
 */
public class SuffixTreeModule implements DsaModule {

    private static final String SOURCE_PATH = "src/com/dsa/suffixtree/SuffixTree.java";

    @Override
    public String getName() {
        return "Suffix Tree (Ukkonen's Algorithm)";
    }

    @Override
    public void run(Scanner scanner) {
        SuffixTree st = new SuffixTree();
        st.build("banana");

        while (true) {
            MenuPrinter.printHeader("MODULE 9: SUFFIX TREE — UKKONEN'S (com.dsa.suffixtree)");
            System.out.println("   1. Build & Display Suffix Tree (with Suffix Links)");
            System.out.println("   2. Pattern Matching (All Occurrences)");
            System.out.println("   3. Substring Checking");
            System.out.println("   4. Longest Common Substring (Generalized Suffix Tree)");
            System.out.println("   5. Longest Repeated Substring");
            System.out.println("   6. Substring Frequency");
            System.out.println("   7. Edit Distance (Levenshtein)");
            System.out.println("   8. Find All Palindromic Substrings");
            System.out.println("   9. Run Full Quick Demo");
            System.out.println("  10. View Full SuffixTree.java Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 10);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> shouldPause = handleBuildAndDisplay(scanner, st);
                    case 2 -> shouldPause = handlePatternMatch(scanner, st);
                    case 3 -> shouldPause = handleContains(scanner, st);
                    case 4 -> shouldPause = handleLcs(scanner);
                    case 5 -> shouldPause = handleLrs(scanner, st);
                    case 6 -> shouldPause = handleFrequency(scanner, st);
                    case 7 -> shouldPause = handleEditDistance(scanner);
                    case 8 -> shouldPause = handlePalindromes(scanner);
                    case 9 -> runFullQuickDemo();
                    case 10 -> CodeViewer.viewFile(SOURCE_PATH);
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

    private boolean handleBuildAndDisplay(Scanner scanner, SuffixTree st) {
        MenuPrinter.printSubHeader("Build & Display Suffix Tree");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "build");
            CodeViewer.viewMethod(SOURCE_PATH, "extend");
            return true;
        }
        if (mode == 1) {
            SuffixTree demo = new SuffixTree();
            demo.build("banana");
            demo.displayTree();
            return true;
        }
        String text = InputHelper.readString(scanner, "Enter text: ");
        st.build(text);
        st.displayTree();
        return true;
    }

    private boolean handlePatternMatch(Scanner scanner, SuffixTree st) {
        MenuPrinter.printSubHeader("Pattern Matching");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "patternMatch");
            return true;
        }
        if (mode == 1) {
            SuffixTree demo = new SuffixTree();
            demo.build("banana");
            System.out.println("  Text: \"banana\", Pattern: \"ana\" -> indices " + demo.patternMatch("ana"));
            return true;
        }
        String pattern = InputHelper.readString(scanner, "Enter pattern to match: ");
        System.out.println("  Matches: " + st.patternMatch(pattern));
        return true;
    }

    private boolean handleContains(Scanner scanner, SuffixTree st) {
        MenuPrinter.printSubHeader("Substring Checking");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "containsSubstring");
            return true;
        }
        if (mode == 1) {
            SuffixTree demo = new SuffixTree();
            demo.build("banana");
            System.out.println("  containsSubstring(\"nan\") -> " + demo.containsSubstring("nan"));
            System.out.println("  containsSubstring(\"xyz\") -> " + demo.containsSubstring("xyz"));
            return true;
        }
        String sub = InputHelper.readString(scanner, "Enter substring: ");
        System.out.println("  containsSubstring(\"" + sub + "\") -> " + st.containsSubstring(sub));
        return true;
    }

    private boolean handleLcs(Scanner scanner) {
        MenuPrinter.printSubHeader("Longest Common Substring");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "longestCommonSubstring");
            return true;
        }
        String s1 = (mode == 1) ? "xabxac" : InputHelper.readString(scanner, "Enter first string: ");
        String s2 = (mode == 1) ? "abcabxabcd" : InputHelper.readString(scanner, "Enter second string: ");
        System.out.println("  LCS(\"" + s1 + "\", \"" + s2 + "\") -> \"" + SuffixTree.longestCommonSubstring(s1, s2) + "\"");
        return true;
    }

    private boolean handleLrs(Scanner scanner, SuffixTree st) {
        MenuPrinter.printSubHeader("Longest Repeated Substring");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "longestRepeatedSubstring");
            return true;
        }
        if (mode == 1) {
            SuffixTree demo = new SuffixTree();
            demo.build("banana");
            System.out.println("  Text: \"banana\" -> \"" + demo.longestRepeatedSubstring() + "\"");
            return true;
        }
        String text = InputHelper.readString(scanner, "Enter text: ");
        st.build(text);
        System.out.println("  Longest Repeated Substring -> \"" + st.longestRepeatedSubstring() + "\"");
        return true;
    }

    private boolean handleFrequency(Scanner scanner, SuffixTree st) {
        MenuPrinter.printSubHeader("Substring Frequency");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "substringFrequency");
            return true;
        }
        if (mode == 1) {
            SuffixTree demo = new SuffixTree();
            demo.build("banana");
            System.out.println("  Text: \"banana\", sub=\"na\" -> frequency = " + demo.substringFrequency("na"));
            return true;
        }
        String sub = InputHelper.readString(scanner, "Enter substring: ");
        System.out.println("  Frequency of \"" + sub + "\" = " + st.substringFrequency(sub));
        return true;
    }

    private boolean handleEditDistance(Scanner scanner) {
        MenuPrinter.printSubHeader("Edit Distance (Levenshtein)");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "editDistance");
            return true;
        }
        String s1 = (mode == 1) ? "kitten" : InputHelper.readString(scanner, "Enter first string: ");
        String s2 = (mode == 1) ? "sitting" : InputHelper.readString(scanner, "Enter second string: ");
        System.out.println("  editDistance(\"" + s1 + "\", \"" + s2 + "\") = " + SuffixTree.editDistance(s1, s2));
        return true;
    }

    private boolean handlePalindromes(Scanner scanner) {
        MenuPrinter.printSubHeader("Find All Palindromic Substrings");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(SOURCE_PATH, "findAllPalindromicSubstrings");
            return true;
        }
        String s = (mode == 1) ? "ababa" : InputHelper.readString(scanner, "Enter string: ");
        System.out.println("  Palindromic Substrings of \"" + s + "\": "
                + SuffixTree.findAllPalindromicSubstrings(s));
        return true;
    }

    private void runFullQuickDemo() {
        MenuPrinter.printSubHeader("Full Quick Demo: Suffix Tree (\"banana\")");
        SuffixTree demo = new SuffixTree();
        demo.build("banana");
        demo.displayTree();

        System.out.println("\n  1. Pattern Matching (\"ana\")          -> " + demo.patternMatch("ana"));
        System.out.println("  2. Contains Substring (\"nan\")        -> " + demo.containsSubstring("nan"));
        System.out.println("  3. Longest Repeated Substring        -> \"" + demo.longestRepeatedSubstring() + "\"");
        System.out.println("  4. Substring Frequency (\"na\")        -> " + demo.substringFrequency("na"));
        System.out.println("  5. LCS(\"xabxac\", \"abcabxabcd\")       -> \""
                + SuffixTree.longestCommonSubstring("xabxac", "abcabxabcd") + "\"");
        System.out.println("  6. Edit Distance(\"kitten\", \"sitting\") -> "
                + SuffixTree.editDistance("kitten", "sitting"));
        System.out.println("  7. Palindromic Substrings (\"ababa\")  -> "
                + SuffixTree.findAllPalindromicSubstrings("ababa"));
    }
}

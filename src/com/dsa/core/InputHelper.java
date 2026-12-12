package com.dsa.core;

import java.util.Scanner;

/**
 * Safe console input utilities built around {@link Scanner#nextLine()} to
 * prevent leftover-newline buffer bugs and {@code InputMismatchException}.
 */
public final class InputHelper {

    private InputHelper() {
    }

    /**
     * Prompts until the user enters a valid integer.
     *
     * @param sc     shared console scanner
     * @param prompt message displayed before reading input
     * @return parsed integer
     */
    public static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("  [!] Input cannot be empty. Please enter an integer.");
                continue;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid integer '" + line + "'. Please try again.");
            }
        }
    }

    /**
     * Prompts until the user enters an integer within [{@code min}, {@code max}].
     *
     * @param sc     shared console scanner
     * @param prompt message displayed before reading input
     * @param min    minimum allowed value (inclusive)
     * @param max    maximum allowed value (inclusive)
     * @return validated integer in range
     */
    public static int readIntInRange(Scanner sc, String prompt, int min, int max) {
        while (true) {
            int value = readInt(sc, prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("  [!] Please enter a number between " + min + " and " + max + ".");
        }
    }

    /**
     * Prompts until the user enters a non-empty trimmed string.
     *
     * @param sc     shared console scanner
     * @param prompt message displayed before reading input
     * @return non-empty trimmed string
     */
    public static String readString(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  [!] Input cannot be empty. Please try again.");
        }
    }

    /**
     * Prompts until the user enters one or more space-separated integers.
     *
     * @param sc     shared console scanner
     * @param prompt message displayed before reading input
     * @return array of parsed integers
     */
    public static int[] readIntArray(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("  [!] Please enter at least one integer.");
                continue;
            }
            String[] tokens = line.split("\\s+");
            int[] result = new int[tokens.length];
            boolean valid = true;
            for (int i = 0; i < tokens.length; i++) {
                try {
                    result[i] = Integer.parseInt(tokens[i]);
                } catch (NumberFormatException e) {
                    System.out.println("  [!] Invalid integer '" + tokens[i] + "'. Use space-separated integers.");
                    valid = false;
                    break;
                }
            }
            if (valid) {
                return result;
            }
        }
    }

    /**
     * Asks the user to choose between Quick Demo mode (1) and Custom Input mode (2).
     *
     * @param sc shared console scanner
     * @return {@code 1} for Quick Demo or {@code 2} for Custom Input
     */
    public static int askMode(Scanner sc) {
        System.out.println("  [1] Quick Demo");
        System.out.println("  [2] Custom Input");
        return readIntInRange(sc, "Choose mode (1-2): ", 1, 2);
    }

    /**
     * Pauses execution until the user presses Enter.
     *
     * @param sc shared console scanner
     */
    public static void waitForEnter(Scanner sc) {
        System.out.print("\nPress Enter to continue...");
        sc.nextLine();
    }
}

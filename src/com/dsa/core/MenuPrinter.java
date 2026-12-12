package com.dsa.core;

/**
 * Lightweight ASCII formatting helpers for consistent CLI menus and headers.
 */
public final class MenuPrinter {

    private static final int WIDTH = 56;
    private static final String DOUBLE_LINE = "=".repeat(WIDTH);
    private static final String SINGLE_LINE = "-".repeat(WIDTH);

    private MenuPrinter() {
    }

    /**
     * Prints a prominent top-level banner.
     *
     * @param title banner text
     */
    public static void printBanner(String title) {
        System.out.println();
        System.out.println(DOUBLE_LINE);
        System.out.println(center(title));
        System.out.println(DOUBLE_LINE);
    }

    /**
     * Prints a module or section header.
     *
     * @param title section title
     */
    public static void printHeader(String title) {
        System.out.println();
        System.out.println(SINGLE_LINE);
        System.out.println("  " + title);
        System.out.println(SINGLE_LINE);
    }

    /**
     * Prints a compact sub-header for individual operations or demos.
     *
     * @param title sub-header text
     */
    public static void printSubHeader(String title) {
        System.out.println();
        System.out.println("-- " + title + " --");
    }

    /**
     * Prints a standard horizontal divider.
     */
    public static void printDivider() {
        System.out.println(SINGLE_LINE);
    }

    private static String center(String text) {
        if (text.length() >= WIDTH) {
            return text;
        }
        int pad = (WIDTH - text.length()) / 2;
        return " ".repeat(pad) + text;
    }
}

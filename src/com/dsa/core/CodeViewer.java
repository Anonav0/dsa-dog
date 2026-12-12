package com.dsa.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Live source code viewer that reads {@code .java} files directly from {@code src/}
 * at runtime so learners can inspect implementations and complexity comments in-app.
 */
public final class CodeViewer {

    private static final Path SOURCE_ROOT = Path.of("src");

    private CodeViewer() {
    }

    /**
     * Prints the full contents of a Java source file with 1-based line numbers.
     *
     * @param relativePath path relative to {@code src/} (e.g. {@code "com/dsa/arrays/ArrayOps.java"})
     */
    public static void viewFile(String relativePath) {
        Path file = resolveSourcePath(relativePath);
        if (file == null) {
            return;
        }

        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            MenuPrinter.printSubHeader("Source: " + file);
            for (int i = 0; i < lines.size(); i++) {
                System.out.printf("%03d | %s%n", i + 1, lines.get(i));
            }
        } catch (IOException e) {
            System.out.println("  [!] Unable to read source file '" + file + "': " + e.getMessage());
        }
    }

    /**
     * Extracts and prints a method (including any Javadoc / {@code O(...)} complexity
     * comments directly above it) by tracking brace depth {@code { ... }}.
     * If overloaded methods share {@code methodName}, all matching overloads are displayed.
     *
     * @param relativePath path relative to {@code src/} (e.g. {@code "com/dsa/arrays/ArrayOps.java"})
     * @param methodName   exact method name to display
     */
    public static void viewMethod(String relativePath, String methodName) {
        if (methodName == null || methodName.isBlank()) {
            System.out.println("  [!] Method name cannot be blank.");
            return;
        }

        Path file = resolveSourcePath(relativePath);
        if (file == null) {
            return;
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("  [!] Unable to read source file '" + file + "': " + e.getMessage());
            return;
        }

        Pattern signaturePattern = Pattern.compile("\\b" + Pattern.quote(methodName.trim()) + "\\s*\\(");
        int braceDepth = 0;
        boolean inBlockComment = false;
        int matchCount = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            String trimmed = line.trim();

            boolean isClassBodyLevel = (braceDepth == 1) && !inBlockComment
                    && !trimmed.startsWith("//") && !trimmed.startsWith("*");

            if (isClassBodyLevel && signaturePattern.matcher(line).find() && isMethodDeclaration(lines, i)) {
                int commentStart = findCommentStart(lines, i);
                int methodEnd = findMethodEnd(lines, i, braceDepth, inBlockComment);

                matchCount++;
                String label = matchCount == 1
                        ? "Method: " + methodName + " (" + file + ")"
                        : "Overload #" + matchCount + ": " + methodName + " (" + file + ")";
                MenuPrinter.printSubHeader(label);

                for (int k = commentStart; k <= methodEnd; k++) {
                    System.out.printf("%03d | %s%n", k + 1, lines.get(k));
                }

                // Advance scan past the printed method body
                braceDepth = 1;
                inBlockComment = false;
                i = methodEnd;
                continue;
            }

            BraceState state = scanLineBraces(line, braceDepth, inBlockComment);
            braceDepth = state.depth;
            inBlockComment = state.inBlockComment;
        }

        if (matchCount == 0) {
            System.out.println("  [!] Method '" + methodName + "' not found in " + file + ".");
        }
    }

    private static Path resolveSourcePath(String relativePath) {
        if (!Files.isDirectory(SOURCE_ROOT)) {
            System.out.println("  [!] Source directory 'src/' not found in current working directory.");
            System.out.println("      Please run from the project root: java -cp bin com.dsa.Main");
            return null;
        }
        if (relativePath == null || relativePath.isBlank()) {
            System.out.println("  [!] Invalid source path.");
            return null;
        }

        String normalized = relativePath.replace('\\', '/').trim();
        if (normalized.startsWith("src/")) {
            normalized = normalized.substring(4);
        }

        Path resolved = SOURCE_ROOT.resolve(normalized).normalize();
        if (!Files.isRegularFile(resolved)) {
            System.out.println("  [!] Source file not found: " + resolved);
            System.out.println("      Ensure you are running from the project root directory.");
            return null;
        }
        return resolved;
    }

    private static boolean isMethodDeclaration(List<String> lines, int startLine) {
        for (int i = startLine; i < lines.size(); i++) {
            String trimmed = lines.get(i).trim();
            if (trimmed.contains("{")) {
                return true;
            }
            if (trimmed.endsWith(";")) {
                return false;
            }
        }
        return false;
    }

    private static int findCommentStart(List<String> lines, int signatureLine) {
        int start = signatureLine;
        boolean insideDocOrBlock = false;

        for (int i = signatureLine - 1; i >= 0; i--) {
            String trimmed = lines.get(i).trim();
            if (insideDocOrBlock) {
                start = i;
                if (trimmed.startsWith("/**") || trimmed.startsWith("/*")) {
                    insideDocOrBlock = false;
                }
            } else if (trimmed.startsWith("@") || trimmed.startsWith("//")) {
                start = i;
            } else if (trimmed.endsWith("*/")) {
                start = i;
                if (!trimmed.startsWith("/*")) {
                    insideDocOrBlock = true;
                }
            } else if (trimmed.isEmpty()) {
                // Stop if we hit a blank line above the comment/annotation block
                break;
            } else {
                break;
            }
        }
        return start;
    }

    private static int findMethodEnd(List<String> lines, int startLine, int initialDepth, boolean initialComment) {
        int depth = initialDepth;
        boolean inComment = initialComment;
        boolean enteredBody = false;

        for (int i = startLine; i < lines.size(); i++) {
            BraceState state = scanLineBraces(lines.get(i), depth, inComment);
            if (state.sawOpenBrace) {
                enteredBody = true;
            }
            depth = state.depth;
            inComment = state.inBlockComment;
            if (enteredBody && depth <= initialDepth) {
                return i;
            }
        }
        return lines.size() - 1;
    }

    private static BraceState scanLineBraces(String line, int depth, boolean inBlockComment) {
        boolean inString = false;
        boolean inChar = false;
        boolean sawOpen = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            char next = (i + 1 < line.length()) ? line.charAt(i + 1) : '\0';

            if (inBlockComment) {
                if (c == '*' && next == '/') {
                    inBlockComment = false;
                    i++;
                }
                continue;
            }

            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }

            if (inChar) {
                if (c == '\\') {
                    i++;
                } else if (c == '\'') {
                    inChar = false;
                }
                continue;
            }

            if (c == '/' && next == '/') {
                break;
            }
            if (c == '/' && next == '*') {
                inBlockComment = true;
                i++;
                continue;
            }
            if (c == '"') {
                inString = true;
                continue;
            }
            if (c == '\'') {
                inChar = true;
                continue;
            }
            if (c == '{') {
                depth++;
                sawOpen = true;
            } else if (c == '}') {
                depth--;
            }
        }

        return new BraceState(depth, inBlockComment, sawOpen);
    }

    private record BraceState(int depth, boolean inBlockComment, boolean sawOpenBrace) {
    }
}

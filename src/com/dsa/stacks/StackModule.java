package com.dsa.stacks;

import com.dsa.core.CodeViewer;
import com.dsa.core.DsaModule;
import com.dsa.core.InputHelper;
import com.dsa.core.MenuPrinter;

import java.util.Scanner;
import java.util.function.IntFunction;

/**
 * Interactive CLI module for Topic 3: Stacks, covering both Array-based and
 * Linked List-based Stack implementations with Tri-Mode and {@link CodeViewer}.
 */
public class StackModule implements DsaModule {

    private static final String ARRAY_STACK_SOURCE = "src/com/dsa/stacks/ArrayStack.java";
    private static final String LINKED_STACK_SOURCE = "src/com/dsa/stacks/LinkedListStack.java";

    private interface StackHandle {
        void push(int value);
        int pop();
        int peek();
        boolean isEmpty();
        boolean isFull();
        int size();
        void display();
    }

    @Override
    public String getName() {
        return "Stacks";
    }

    @Override
    public void run(Scanner scanner) {
        while (true) {
            MenuPrinter.printHeader("MODULE 3: STACKS (com.dsa.stacks)");
            System.out.println("   1. Array-Based Stack");
            System.out.println("   2. Linked List-Based Stack");
            System.out.println("   3. View Full Source Files");
            MenuPrinter.printDivider();
            System.out.println("   0. Back to Main Menu");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 3);
            switch (choice) {
                case 0 -> {
                    return;
                }
                case 1 -> runStackMenu(scanner, "ARRAY-BASED STACK", ARRAY_STACK_SOURCE, StackModule::wrapArrayStack);
                case 2 -> runStackMenu(scanner, "LINKED LIST-BASED STACK", LINKED_STACK_SOURCE, StackModule::wrapLinkedStack);
                case 3 -> viewFullSourceMenu(scanner);
                default -> System.out.println("  [!] Unknown option.");
            }
        }
    }

    private void runStackMenu(
            Scanner scanner,
            String title,
            String sourcePath,
            IntFunction<StackHandle> factory) {

        StackHandle stack = factory.apply(4);

        while (true) {
            MenuPrinter.printHeader(title + " (com.dsa.stacks)");
            stack.display();
            System.out.println("  Size: " + stack.size() + " | Empty: " + stack.isEmpty() + " | Full: " + stack.isFull());
            MenuPrinter.printDivider();
            System.out.println("   1. Run Full Quick Demo");
            System.out.println("   2. Push");
            System.out.println("   3. Pop");
            System.out.println("   4. Peek");
            System.out.println("   5. IsEmpty");
            System.out.println("   6. IsFull");
            System.out.println("   7. Size");
            System.out.println("   8. Create New Stack (Custom Capacity)");
            System.out.println("   9. View Full Source");
            MenuPrinter.printDivider();
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select an option: ", 0, 9);
            if (choice == 0) {
                return;
            }

            boolean shouldPause = true;
            try {
                switch (choice) {
                    case 1 -> runFullQuickDemo(title, factory);
                    case 2 -> shouldPause = handlePush(scanner, stack, sourcePath, factory);
                    case 3 -> shouldPause = handlePop(scanner, stack, sourcePath, factory);
                    case 4 -> shouldPause = handlePeek(scanner, stack, sourcePath, factory);
                    case 5 -> shouldPause = handleCheck(scanner, "IsEmpty", stack.isEmpty(), "isEmpty", sourcePath);
                    case 6 -> shouldPause = handleCheck(scanner, "IsFull", stack.isFull(), "isFull", sourcePath);
                    case 7 -> shouldPause = handleCheck(scanner, "Size", stack.size(), "size", sourcePath);
                    case 8 -> {
                        int cap = InputHelper.readInt(scanner, "Enter positive capacity (0 for unbounded if LinkedListStack): ");
                        if (cap == 0 && sourcePath.equals(LINKED_STACK_SOURCE)) {
                            stack = wrapUnboundedLinkedStack();
                            System.out.println("  Created unbounded LinkedListStack.");
                        } else {
                            stack = factory.apply(cap);
                            System.out.println("  Created stack with capacity " + cap + ".");
                        }
                    }
                    case 9 -> CodeViewer.viewFile(sourcePath);
                    default -> System.out.println("  [!] Unknown option.");
                }
            } catch (IllegalStateException | IllegalArgumentException ex) {
                System.out.println("  [!] Error: " + ex.getMessage());
            }

            if (shouldPause) {
                InputHelper.waitForEnter(scanner);
            }
        }
    }

    private boolean handlePush(
            Scanner scanner, StackHandle stack, String sourcePath, IntFunction<StackHandle> factory) {
        MenuPrinter.printSubHeader("Push");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(sourcePath, "push");
            return true;
        }
        if (mode == 1) {
            StackHandle demo = factory.apply(3);
            demo.push(10);
            demo.push(20);
            demo.push(30);
            demo.display();
            System.out.println("  isFull() = " + demo.isFull());
            return true;
        }
        int val = InputHelper.readInt(scanner, "Enter value to push: ");
        stack.push(val);
        stack.display();
        return true;
    }

    private boolean handlePop(
            Scanner scanner, StackHandle stack, String sourcePath, IntFunction<StackHandle> factory) {
        MenuPrinter.printSubHeader("Pop");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(sourcePath, "pop");
            return true;
        }
        if (mode == 1) {
            StackHandle demo = factory.apply(3);
            demo.push(10);
            demo.push(20);
            demo.display();
            System.out.println("  pop() -> " + demo.pop());
            demo.display();
            return true;
        }
        System.out.println("  pop() -> " + stack.pop());
        stack.display();
        return true;
    }

    private boolean handlePeek(
            Scanner scanner, StackHandle stack, String sourcePath, IntFunction<StackHandle> factory) {
        MenuPrinter.printSubHeader("Peek");
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(sourcePath, "peek");
            return true;
        }
        if (mode == 1) {
            StackHandle demo = factory.apply(3);
            demo.push(100);
            demo.push(200);
            demo.display();
            System.out.println("  peek() -> " + demo.peek());
            return true;
        }
        System.out.println("  peek() -> " + stack.peek());
        return true;
    }

    private boolean handleCheck(
            Scanner scanner, String label, Object currentValue, String methodName, String sourcePath) {
        MenuPrinter.printSubHeader(label);
        int mode = InputHelper.askMode(scanner);
        if (mode == 0) {
            return false;
        }
        if (mode == 3) {
            CodeViewer.viewMethod(sourcePath, methodName);
            return true;
        }
        System.out.println("  " + methodName + "() = " + currentValue);
        return true;
    }

    private void runFullQuickDemo(String title, IntFunction<StackHandle> factory) {
        MenuPrinter.printSubHeader("Full Quick Demo: " + title + " (capacity = 3)");
        StackHandle demo = factory.apply(3);
        System.out.println("Initially -> isEmpty=" + demo.isEmpty() + ", isFull=" + demo.isFull() + ", size=" + demo.size());
        demo.display();

        System.out.println("\nPushing 10, 20, 30:");
        demo.push(10);
        demo.push(20);
        demo.push(30);
        demo.display();
        System.out.println("isFull=" + demo.isFull() + ", size=" + demo.size() + ", peek=" + demo.peek());

        try {
            System.out.println("\nAttempting push(40) on full stack:");
            demo.push(40);
        } catch (IllegalStateException ex) {
            System.out.println("  Caught expected overflow -> " + ex.getMessage());
        }

        System.out.println("\nPopping all elements:");
        while (!demo.isEmpty()) {
            System.out.println("  pop() -> " + demo.pop());
        }
        demo.display();
        System.out.println("isEmpty=" + demo.isEmpty() + ", size=" + demo.size());
    }

    private void viewFullSourceMenu(Scanner scanner) {
        while (true) {
            MenuPrinter.printSubHeader("View Stack Source Files");
            System.out.println("   1. ArrayStack.java");
            System.out.println("   2. LinkedListStack.java");
            System.out.println("   0. Back");

            int choice = InputHelper.readIntInRange(scanner, "Select file (0-2): ", 0, 2);
            if (choice == 0) {
                return;
            }
            String path = choice == 1 ? ARRAY_STACK_SOURCE : LINKED_STACK_SOURCE;
            CodeViewer.viewFile(path);
            InputHelper.waitForEnter(scanner);
        }
    }

    private static StackHandle wrapArrayStack(int capacity) {
        ArrayStack s = new ArrayStack(capacity);
        return new StackHandle() {
            @Override public void push(int value) { s.push(value); }
            @Override public int pop() { return s.pop(); }
            @Override public int peek() { return s.peek(); }
            @Override public boolean isEmpty() { return s.isEmpty(); }
            @Override public boolean isFull() { return s.isFull(); }
            @Override public int size() { return s.size(); }
            @Override public void display() { s.display(); }
        };
    }

    private static StackHandle wrapLinkedStack(int capacity) {
        LinkedListStack s = new LinkedListStack(capacity);
        return adaptLinkedStack(s);
    }

    private static StackHandle wrapUnboundedLinkedStack() {
        return adaptLinkedStack(new LinkedListStack());
    }

    private static StackHandle adaptLinkedStack(LinkedListStack s) {
        return new StackHandle() {
            @Override public void push(int value) { s.push(value); }
            @Override public int pop() { return s.pop(); }
            @Override public int peek() { return s.peek(); }
            @Override public boolean isEmpty() { return s.isEmpty(); }
            @Override public boolean isFull() { return s.isFull(); }
            @Override public int size() { return s.size(); }
            @Override public void display() { s.display(); }
        };
    }
}

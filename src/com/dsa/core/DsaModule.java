package com.dsa.core;

import java.util.Scanner;

/**
 * Contract for every Data Structures & Algorithms topic module.
 * Implementations are registered in {@link com.dsa.Main} and invoked
 * dynamically from the main CLI menu.
 */
public interface DsaModule {

    /**
     * Returns the display name shown in the main menu.
     *
     * @return module title
     */
    String getName();

    /**
     * Runs the interactive sub-menu for this module.
     *
     * @param scanner shared console input scanner
     */
    void run(Scanner scanner);
}

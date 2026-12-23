package edu.cscc;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * SLIDE 7 - "The Scanner trap"
 * <p>
 * The single most expensive bug in this unit. Every term, somebody loses an evening
 * to it.
 * <p>
 * The mental model: a Scanner holds a CURSOR into the input. nextDouble() looks at
 * the next token, cannot turn "sunny" into a double, and throws BEFORE advancing the
 * cursor. Catching the exception puts you back at the top of the loop with the cursor
 * in exactly the same place - so the next call reads the same bad token and throws
 * again. Forever.
 * <p>
 * The one sentence worth memorising:
 * <p>
 *   Catching an exception puts your PROGRAM back in control.
 *   It does not put the WORLD back the way it was.
 * <p>
 * The same shape appears with files (a half-read stream stays half-read) and with
 * network calls (a failed request does not un-send itself). That is the reason
 * finally and try-with-resources exist - see Demo15_Cleanup.
 * <p>
 * NOTE: broken() has an attempt guard so this demo terminates. The real bug has no
 * guard, which is precisely why it hangs.
 */
public class Demo07_ScannerTrap {

    private static final int GUARD = 20;   // the real bug has no such guard

    public static void main(String[] args) {
        broken();
        System.out.println();
        fixed();
    }

    /** BROKEN - catches the exception but never consumes the bad token. */
    static void broken() {
        System.out.println("=== BROKEN: infinite loop ===");
        Scanner scnr = new Scanner("sunny\n72.5\n");
        boolean needInput = true;
        double tempF = 0.0;
        int attempts = 0;

        while (needInput) {
            try {
                tempF = scnr.nextDouble();
                needInput = false;
            } catch (InputMismatchException e) {
                System.out.println("  attempt " + (++attempts) + ": Try again");
                // NOTHING consumes "sunny", so the next nextDouble() reads it again.
//                if (attempts >= GUARD) {
//                    System.out.println("  ABORTED after " + GUARD
//                                       + " attempts. Without this guard it would run forever.");
//                    scnr.close();
//                    return;
//                }
            }
        }
        System.out.println("  got " + tempF);
        scnr.close();
    }

    /** CORRECT - one extra line throws the bad token away. */
    static void fixed() {
        System.out.println("=== CORRECT: clears the bad token ===");
        Scanner scnr = new Scanner("sunny\n72.5\n");
        boolean needInput = true;
        double tempF = 0.0;
        int attempts = 0;

        while (needInput) {
            try {
                tempF = scnr.nextDouble();
                needInput = false;
            } catch (InputMismatchException e) {
                System.out.println("  attempt " + (++attempts) + ": Try again");
                scnr.nextLine();   // <-- THE FIX: discard the rest of the bad line
            }
        }
        System.out.println("  got " + tempF + " after " + attempts + " bad attempt(s)");
        scnr.close();
    }
}

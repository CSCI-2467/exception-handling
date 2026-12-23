package edu.cscc;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * SLIDE 13 - "Where should this be handled?"
 * <p>
 * This is the actual skill being graded. Everything before it was syntax.
 * <p>
 * Three questions, in order:
 *   1. Can I actually fix it here?                  YES -> catch it here.
 *   2. Do I know what the right response is?        NO  -> declare it and let it climb.
 *   3. Would the caller be better informed than me? YES -> declare it and let it climb.
 * <p>
 * The sentence underneath all three:
 * <p>
 *   A method that PRINTS an error has decided, on the caller's behalf, what should
 *   happen. A method that THROWS lets the caller decide.
 * <p>
 * readTemp does not know whether it is being called by an interactive console app
 * (which should re-prompt), a batch job (which should skip and continue), or a
 * monitoring alarm (which should page somebody at 2am). Only the caller knows.
 * <p>
 * Run this. The output of the WRONG version is the whole argument.
 */
public class Demo13_WhereToHandle {

    /** WRONG - decides too early, and lies about it. */
    static double readTempWrong(Scanner in) {
        try {
            return in.nextDouble();
        } catch (InputMismatchException e) {
            System.out.println("    (readTempWrong printed: bad)");
            return 0.0;   // SENTINEL VALUE. 0.0 is also a perfectly valid temperature.
        }
    }

    /** RIGHT - reports what happened and lets the caller decide what it means. */
    static double readTempRight(Scanner in) throws SensorRangeException {
        double tempF = in.nextDouble();
        if (SensorRangeException.isOutOfRange(tempF)) {
            throw new SensorRangeException("R2", tempF);
        }
        return tempF;
    }

    public static void main(String[] args) {

        System.out.println("=== The sentinel-value trap ===");
        double a = readTempWrong(new Scanner("sunny"));
        System.out.println("  readTempWrong(\"sunny\") returned " + a);
        double b = readTempWrong(new Scanner("0.0"));
        System.out.println("  readTempWrong(\"0.0\")   returned " + b);
        System.out.println();
        System.out.println("  Same value. One was a sensor failure, one was a freezing roof.");
        System.out.println("  The caller CANNOT tell them apart. That is the whole argument");
        System.out.println("  for exceptions: failure and data must not share one channel.");

        System.out.println();
        System.out.println("=== The same job, done right ===");
        String[] values = { "72.5", "0.0", "412.0" };
        for (String value : values) {
            Scanner scnr = new Scanner(value);
            try {
                double tempF = readTempRight(scnr);
                System.out.println("  \"" + value + "\" -> usable reading " + tempF + " F");
            } catch (SensorRangeException e) {
                // THE CALLER decides. A batch job skips. An alarm would page someone.
                System.out.println("  \"" + value + "\" -> " + e.getMessage());
                System.out.println("           caller's decision: skip this row, keep processing");
            }
            scnr.close();
        }
    }
}

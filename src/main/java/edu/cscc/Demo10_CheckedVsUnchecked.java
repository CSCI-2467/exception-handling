package edu.cscc;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * SLIDE 10 - "Checked vs unchecked, and the rule the compiler enforces"
 * <p>
 * Catch-or-specify: if a method contains code that can throw a CHECKED exception,
 * that method must either catch it or declare it with throws. Code that does
 * neither will not compile.
 * <p>
 * See broken/B10_CheckedNotHandled.java.txt for the version that will not compile,
 * and the exact compiler message.
 * <p>
 * Part 3 of this demo is not on the slide and is worth five minutes of class time:
 * integer division by zero throws, floating-point division by zero does not. A
 * silent NaN is worse than a loud exception, because NaN propagates through every
 * calculation downstream and ends up in your report.
 */
public class Demo10_CheckedVsUnchecked {

    public static void main(String[] args) {

        // ---- 1. UNCHECKED: compiles fine, dies at runtime --------------------
        System.out.println("=== 1. Unchecked: the compiler says nothing ===");
        int total = 7;
        int count = 0;
        try {
            int avg = total / count;
            System.out.println("  average = " + avg);
        } catch (ArithmeticException e) {
            System.out.println("  ArithmeticException: " + e.getMessage());
        }

        // ---- 2. CHECKED: the compiler forced this try/catch to exist ---------
        System.out.println();
        System.out.println("=== 2. Checked: the compiler made me write this ===");
        try {
            Scanner f = new Scanner(Path.of("data/readings.csv"));   // throws IOException
            System.out.println("  first row: " + f.nextLine());
            f.close();
        } catch (IOException e) {
            System.out.println("  IOException: " + e);
        }

        // ---- 3. The half of this nobody warns you about ----------------------
        System.out.println();
        System.out.println("=== 3. Division by zero does not always throw ===");
        double dTotal = 7.0;
        System.out.println("  int    7 / 0   -> ArithmeticException (part 1 above)");
        System.out.println("  double 7.0 / 0 -> " + (dTotal / count) + "   <- no exception");
        System.out.println("  double 0.0 / 0 -> " + (0.0 / count) + "        <- no exception");
        System.out.println();
        System.out.println("  NaN is not an error value you can test for with ==.");
        System.out.println("  NaN == NaN is " + (Double.NaN == Double.NaN)
                           + ". Use Double.isNaN(x) instead.");
        System.out.println("  Better still: check count == 0 BEFORE you divide.");
        System.out.println("  WeatherLogger.summarize() does exactly that - see the comment there.");
    }
}

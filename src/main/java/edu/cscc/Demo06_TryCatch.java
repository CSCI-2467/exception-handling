package edu.cscc;

import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * SLIDE 6 - "try / catch: the anatomy and the two paths"
 * <p>
 * The same four lines of code, run twice, with two different inputs. Watch which
 * lines run and which do not.
 * <p>
 *   HAPPY PATH  - every line in the try runs, the catch is skipped entirely,
 *                 execution continues after the whole try/catch.
 *   EXCEPTION   - the try block is ABANDONED at the failing line (logReading
 *                 never runs), control jumps to the first matching catch, and
 *                 execution resumes AFTER the try/catch - never back inside it.
 * <p>
 * The scanners here read from a String instead of System.in so the demo is
 * repeatable. new Scanner(System.in) behaves identically.
 */
public class Demo06_TryCatch {

    public static void main(String[] args) {
        readOneReading("72.5");    // happy path
        readOneReading("sunny");   // exception path
    }

    static void readOneReading(String simulatedInput) {
        System.out.println("--- the sensor sent: \"" + simulatedInput + "\" ---");
        Scanner scnr = new Scanner(simulatedInput);

        // Declare it ABOVE the try. A variable declared INSIDE the try is out of
        // scope after it - that is the number one beginner mistake on this slide.
        double tempF = 0.0;

        try {                                        // try block
            tempF = scnr.nextDouble();
            logReading(tempF);                       // does NOT run on the exception path
        } catch (InputMismatchException e) {           // catch parameter type + variable
            System.out.println("  Not a number - reading skipped.");   // handler body
        }

        System.out.println("  Carrying on. tempF is " + tempF);
        System.out.println();
        scnr.close();
    }

    static void logReading(double tempF) {
        System.out.println("  Logged " + tempF + " F");
    }
}

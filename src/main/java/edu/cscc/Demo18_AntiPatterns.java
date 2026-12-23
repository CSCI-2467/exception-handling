package edu.cscc;

/**
 * SLIDE 18 - "Four ways to handle exceptions badly"
 * <p>
 * Each method below is wrong on purpose. Run it and watch what the program reports
 * - or fails to report.
 * <p>
 * THE RULE THAT REPLACES ALL FOUR:
 *   A catch block must do one of exactly three things:
 *     recover, report with enough context to act on, or re-throw something
 *     more meaningful.
 *   If it does none of those, delete it and let the exception propagate.
 */
public class Demo18_AntiPatterns {

    public static void main(String[] args) throws Exception {
        theSwallow();
        theBlanketCatch();
        flowControl();
        logAndRethrow();
        theFixedVersion();
    }

    /** 1. THE SWALLOW - the one you will actually write. */
    static void theSwallow() {
        System.out.println("=== 1. The swallow ===");
        int[] daily = new int[7];
        try {
            daily[9] = 72;
        } catch (ArrayIndexOutOfBoundsException e) {
            // nothing here
        }
        System.out.println("  Program says: everything is fine.");
        System.out.println("  Reality: the reading was never stored and nobody will ever know.");
        System.out.println("  Making a compiler error go away is not the same as fixing it.");
        System.out.println();
    }

    /** 2. THE BLANKET CATCH - the one that looks responsible. */
    static void theBlanketCatch() {
        System.out.println("=== 2. The blanket catch ===");
        try {
            entireProgram();
        } catch (Exception e) {
            System.out.println("  something broke");
        }
        System.out.println("  That message covers a missing file, a bad reading, AND");
        System.out.println("  your own typo. All three reported identically. Useless.");
        System.out.println();
    }

    static void entireProgram() {
        String station = null;
        System.out.println(station.length());   // a typo-grade bug, caught as if it were a failure
    }

    /** 3. FLOW CONTROL - using an exception instead of a loop condition. */
    static void flowControl() {
        System.out.println("=== 3. Flow control ===");
        int[] readings = { 71, 72, 73 };
        int i = 0;
        try {
            while (true) {
                System.out.println("  reading " + readings[i]);
                i++;
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            // "the loop is over"
        }
        System.out.println("  Slower, unreadable, and it hides genuine off-by-one bugs");
        System.out.println("  that happen to have exactly this shape. Write i < readings.length.");
        System.out.println();
    }

    /** 4. LOG AND RETHROW THE SAME THING - the one that fills log files. */
    static void logAndRethrow() {
        System.out.println("=== 4. Log and re-throw the same thing ===");
        try {
            middleLayer();
        } catch (IllegalStateException e) {
            System.out.println("  main also reports: " + e.getMessage());
        }
        System.out.println("  One failure, reported twice, from two places. Pick one:");
        System.out.println("  handle it, or pass it on. Not both.");
        System.out.println();
    }

    static void middleLayer() {
        try {
            throw new IllegalStateException("sensor feed dropped");
        } catch (IllegalStateException e) {
            System.out.println("  middleLayer reports: " + e.getMessage());
            throw e;                                   // ...and throws it anyway
        }
    }

    /** What all four should have looked like. */
    static void theFixedVersion() {
        System.out.println("=== The fixed version ===");
        int[] daily = new int[7];
        int index = 9;
        try {
            daily[index] = 72;
            System.out.println("  stored");
        } catch (ArrayIndexOutOfBoundsException e) {
            // REPORT, with enough context that somebody could act on it.
            System.out.println("  Could not store reading 72 at day index " + index
                               + ": the week only has " + daily.length + " days."
                               + " Reading dropped, processing continues.");
        }
    }
}

package edu.cscc;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * SLIDE 15 - "Closing things: try-with-resources, and when you still need finally"
 * <p>
 * No, try-with-resources did not replace finally. They do different jobs:
 * <p>
 *   try-with-resources   closes things.
 *   finally              does anything ELSE that must happen regardless.
 * <p>
 * Part 3 is the modern detail the chapter does not have: if the try body throws AND
 * close() also throws, try-with-resources keeps the first exception and ATTACHES the
 * second to it. e.getSuppressed() still has it. The old finally pattern silently
 * threw the real failure away - the close() exception replaced it and you never
 * found out what actually went wrong.
 */
public class Demo15_Cleanup {

    public static void main(String[] args) {
        theFinallyWay("data/readings.csv");
        theModernWay("data/readings.csv");
        suppressedExceptions();
        finallyStillHasAJob();
    }

    /** Correct, and easy to get wrong. Note the null check - it is not optional. */
    static void theFinallyWay(String path) {
        System.out.println("=== finally ===");
        Scanner f = null;
        try {
            f = new Scanner(Path.of(path));
            System.out.println("  first row: " + f.nextLine());
        } catch (IOException e) {
            System.out.println("  IOException: " + e.getMessage());
        } finally {
            // If the Scanner CONSTRUCTOR threw, f was never assigned. Calling
            // close() on null throws a NullPointerException from inside your own
            // cleanup code, which is a genuinely confusing bug to chase.
            if (f != null) {
                f.close();
                System.out.println("  closed (by hand)");
            }
        }
    }

    /** Your default for anything you open. */
    static void theModernWay(String path) {
        System.out.println();
        System.out.println("=== try-with-resources ===");
        try (Scanner f = new Scanner(Path.of(path))) {
            System.out.println("  first row: " + f.nextLine());
        } catch (IOException e) {
            System.out.println("  IOException: " + e.getMessage());
        }
        System.out.println("  closed automatically, on every exit path");
        // Several resources: separate them with ; inside the parentheses.
        // They are closed in REVERSE declaration order.
    }

    /** What happens when the body fails AND close() fails. */
    static void suppressedExceptions() {
        System.out.println();
        System.out.println("=== suppressed exceptions (Java 7+) ===");
        try (FlakySensorFeed feed = new FlakySensorFeed("roof-array")) {
            feed.read();
        } catch (Exception e) {
            System.out.println("  caught     : " + e.getMessage());
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("  suppressed : " + suppressed.getMessage());
            }
            System.out.println("  The REAL failure survived. The old finally pattern would");
            System.out.println("  have reported only the close() failure.");
        }
    }

    /** The job try-with-resources cannot do: cleanup that is not closing. */
    static void finallyStillHasAJob() {
        System.out.println();
        System.out.println("=== finally still has a job ===");
        int rowsProcessed = 0;
        try {
            rowsProcessed = 3;
            throw new IllegalStateException("sensor feed dropped midway");
        } catch (IllegalStateException e) {
            System.out.println("  " + e.getMessage());
        } finally {
            // Writing a partial result, releasing a lock, logging that an attempt
            // finished. try-with-resources only closes - it cannot do this.
            System.out.println("  partial result recorded: " + rowsProcessed + " rows processed");
        }
    }

    /** A resource that fails while you use it AND fails again while closing. */
    static class FlakySensorFeed implements AutoCloseable {
        private final String name;

        FlakySensorFeed(String name) {
            this.name = name;
            System.out.println("  opened     : " + name);
        }

        void read() {
            throw new IllegalStateException("the feed from " + name + " dropped mid-read");
        }

        @Override
        public void close() {
            throw new IllegalStateException("close() also failed for " + name);
        }
    }
}

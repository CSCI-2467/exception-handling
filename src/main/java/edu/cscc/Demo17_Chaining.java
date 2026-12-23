package edu.cscc;

/**
 * SLIDE 17 - "Do not lose the original cause"
 * <p>
 * Exception chaining has existed since Java 1.4, but your chapter never mentions it
 * and every real stack trace you will ever read contains "Caused by:".
 * <p>
 * Think of it as evidence handling. The first version below is a detective who
 * throws away the murder weapon and leaves a note saying "something happened in
 * row 3". The second one keeps the weapon.
 * <p>
 * The rule: whenever you catch one exception and throw a DIFFERENT one, pass the
 * original as the cause. It costs one argument.
 * <p>
 *   super(message, cause)   in your exception's constructor
 *   e.getCause()            to get it back
 *   "Caused by:"            is how a printed stack trace shows it
 */
public class Demo17_Chaining {

    public static void main(String[] args) {
        String badRow = "R3,ERR,41";

        System.out.println("=== Evidence destroyed ===");
        try {
            evidenceDestroyed(badRow, 3);
        } catch (LogFormatException e) {
            System.out.println("  message  : " + e.getMessage());
            System.out.println("  getCause(): " + e.getCause());
            System.out.println("  You know the row number. You do not know which field,");
            System.out.println("  what the bad value was, or why it failed.");
        }

        System.out.println();
        System.out.println("=== Cause preserved ===");
        try {
            causePreserved(badRow, 3);
        } catch (LogFormatException e) {
            System.out.println("  message   : " + e.getMessage());
            System.out.println("  getCause(): " + e.getCause());
            System.out.println();
            System.out.println("  and the printed stack trace:");
            e.printStackTrace(System.out);
        }
    }

    /** DO NOT DO THIS. The NumberFormatException and its trace are gone for good. */
    static void evidenceDestroyed(String row, int rowNumber) throws LogFormatException {
        try {
            Double.parseDouble(row.split(",")[1]);
        } catch (NumberFormatException e) {
            throw new LogFormatException("bad row " + rowNumber, rowNumber);
        }
    }

    /** DO THIS. One extra argument, and the original failure rides along. */
    static void causePreserved(String row, int rowNumber) throws LogFormatException {
        try {
            Double.parseDouble(row.split(",")[1]);
        } catch (NumberFormatException e) {
            throw new LogFormatException("bad row " + rowNumber, rowNumber, e);
        }
    }
}

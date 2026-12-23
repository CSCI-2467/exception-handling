package edu.cscc;

/**
 * A row in the log file could not be understood.
 * <p>
 * Unit 10, slide 17 - "Do not lose the original cause".
 * <p>
 * Note the TWO constructors. The second one takes a Throwable cause and passes it
 * to super(message, cause). That is exception chaining: the new exception carries
 * the original one inside it, getCause() hands it back, and a printed stack trace
 * shows both, joined by the line "Caused by:".
 * <p>
 * Add a (message, cause) constructor to every exception type you write. It costs
 * one line and it is the difference between "bad row 14" and "bad row 14, caused by
 * NumberFormatException: For input string: ERR".
 */
public class LogFormatException extends Exception {

    private final int rowNumber;

    /** Use when there is no underlying exception to carry. */
    public LogFormatException(String message, int rowNumber) {
        super(message);
        this.rowNumber = rowNumber;
    }

    /** Use whenever you caught something and are throwing this instead. */
    public LogFormatException(String message, int rowNumber, Throwable cause) {
        super(message, cause);
        this.rowNumber = rowNumber;
    }

    public int getRowNumber() {
        return rowNumber;
    }
}

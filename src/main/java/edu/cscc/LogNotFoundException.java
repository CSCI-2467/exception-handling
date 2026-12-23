package edu.cscc;

/**
 * The day's weather log could not be opened at all.
 * <p>
 * Unit 10, slides 13 and 17.
 * <p>
 * Why wrap the IOException instead of just letting it propagate? Because the caller
 * of WeatherLogger.summarize() should not have to know that we happen to read the
 * log with java.nio.file. If we switch to a database tomorrow, every caller's
 * catch (IOException e) block breaks. Wrapping gives callers a stable type to catch.
 * <p>
 * Chaining means that stability costs nothing diagnostically - the original
 * IOException is still inside, reachable with getCause(), and still printed under
 * "Caused by:".
 */
public class LogNotFoundException extends Exception {

    private final String path;

    public LogNotFoundException(String path, Throwable cause) {
        super("No weather log could be read at \"" + path + "\"", cause);
        this.path = path;
    }

    public String getPath() {
        return path;
    }
}

package edu.cscc;

/**
 * SLIDE 5 - "When nobody handles it: read the stack trace"
 * <p>
 * This program crashes ON PURPOSE. That is the whole point - do not fix it.
 * <p>
 * Run it from the project root and read the output:
 *   ./mvnw -q compile exec:exec -Ddemo=Demo05_Unhandled
 * <p>
 *   Exception in thread "main" java.lang.NullPointerException:
 *           Cannot invoke "String.trim()" because "station" is null
 *           at edu.cscc.Demo05_Unhandled.parseRow(Demo05_Unhandled.java:NN)
 *           at edu.cscc.Demo05_Unhandled.summarize(Demo05_Unhandled.java:NN)
 *           at edu.cscc.Demo05_Unhandled.main(Demo05_Unhandled.java:NN)
 * <p>
 * Read it in three moves:
 *   1. WHAT broke      - the TYPE on the first line.
 *   2. WHERE it broke  - the LAST line that names a file YOU wrote.
 *   3. HOW it got there - the frames in between are the call chain, most recent at
 *                         the top, oldest at the bottom.
 * <p>
 * ---------------------------------------------------------------------------
 * ABOUT THAT SECOND LINE (this matters, and it is why Maven compiles with -g)
 * <p>
 * "Cannot invoke ... because "station" is null" is a HELPFUL NullPointerException,
 * JEP 358, shipped in Java 14 and on by default since Java 15. Before that, this
 * same crash printed "java.lang.NullPointerException" and a line number, and you
 * had to guess which of the references on that line was null.
 * <p>
 * The JVM can only print the VARIABLE NAME if the class file carries a local
 * variable table, which javac only emits when you compile with -g (or -g:vars).
 * Without it you get "<parameter1>" instead of "station" - still useful, less so.
 * Most IDEs compile with -g by default. Maven does too.
 * <p>
 * Try it both ways (clean forces a recompile with the new setting):
 *   ./mvnw -q clean compile exec:exec -Ddemo=Demo05_Unhandled
 *   ./mvnw -q clean compile exec:exec -Ddemo=Demo05_Unhandled -Dmaven.compiler.debug=false
 * ---------------------------------------------------------------------------
 */
public class Demo05_Unhandled {

    public static void main(String[] args) {
        System.out.println("Summarising yesterday's log...");
        summarize();
        System.out.println("This line never runs.");
    }

    private static void summarize() {
        String station = lookupStationName("R2");
        parseRow(station, "R2,72.5,44");
    }

    private static void parseRow(String station, String row) {
        System.out.println("Station: " + station.trim() + "  Row: " + row);
    }

    /** Returns null because nobody ever registered a name for this station. */
    private static String lookupStationName(String sensorId) {
        return null;
    }
}

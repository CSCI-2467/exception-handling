package edu.cscc;

import java.util.Objects;
import java.util.Optional;

/**
 * SLIDE 20 - "Modern Java your chapter predates"
 * <p>
 * None of this is advanced. All of it is in codebases you will read.
 * <p>
 *   catch (A | B e)                 Java 7   - Demo12_Handlers
 *   try (var f = ...)               Java 7   - Demo15_Cleanup
 *   e.getSuppressed()               Java 7   - Demo15_Cleanup
 *   Files, Path                     Java 7/11 - Demo14_ReadingFiles
 *   helpful NullPointerException    Java 15  - Demo05_Unhandled
 *   Objects.requireNonNull          Java 7   - part 1 below
 *   Optional<T>                     Java 8   - part 2 below
 * <p>
 * The one-sentence version: exceptions are for things that genuinely went wrong.
 * Java has spent fifteen years making it easier to say exactly what went wrong, and
 * to stop saying it in ways that destroy the evidence.
 */
public class Demo20_ModernToolkit {

    public static void main(String[] args) {
        requireNonNullDemo();
        optionalDemo();
        parseDoubleSurprises();
    }

    /**
     * 1. Objects.requireNonNull - fail fast, at the boundary, with a message.
     * <p>
     * The failure mode it prevents is the worst kind of NullPointerException: a null
     * is stored in a field in one place and blows up in a completely different method
     * twenty minutes later. requireNonNull moves the failure to the moment the bad
     * value ARRIVED, and names what was null.
     */
    static void requireNonNullDemo() {
        System.out.println("=== 1. Objects.requireNonNull ===");

        try {
            Station bad = new Station(null, "roof");
            System.out.println(bad);
        } catch (NullPointerException e) {
            System.out.println("  thrown at the constructor: " + e.getMessage());
            System.out.println("  not twenty minutes later, somewhere else, with no message.");
        }

        Station good = new Station("R2", "roof");
        System.out.println("  " + good);
        System.out.println();
    }

    /**
     * 2. Optional<T> - absence is not an error.
     * <p>
     * "The sensor was not found" is not an exceptional event. It is a normal possible
     * answer, and modelling it as an exception is using the wrong tool. Returning null
     * is the other wrong tool, because the caller forgets to check.
     * <p>
     * You will meet this properly in the collections unit. Recognise it for now.
     */
    static void optionalDemo() {
        System.out.println("=== 2. Optional<T> ===");
        for (String id : new String[] { "R2", "R9" }) {
            Optional<Station> found = findStation(id);
            if (found.isPresent()) {
                System.out.println("  " + id + " -> " + found.get());
            } else {
                System.out.println("  " + id + " -> not registered (a normal answer, not a failure)");
            }
        }
        System.out.println();
    }

    static Optional<Station> findStation(String sensorId) {
        if ("R2".equals(sensorId)) {
            return Optional.of(new Station("R2", "roof"));
        }
        return Optional.empty();
    }

    /**
     * 3. Double.parseDouble is stricter - AND looser - than you expect.
     * <p>
     * The one that surprises everybody: "72.5F" PARSES. The trailing f/F/d/D is a
     * legal float-type suffix in Java's floating-point literal grammar, so
     * parseDouble accepts it and returns 72.5. If you were counting on that to be
     * rejected, it will not be.
     */
    static void parseDoubleSurprises() {
        System.out.println("=== 3. What Double.parseDouble actually accepts ===");
        String[] values = { "72.5", "72.5F", "72.5d", " 72.5 ", "7.2e1", "", "ERR", "72,5", "1,234" };
        for (String value : values) {
            tryParse(value);
        }
        System.out.println();
        System.out.println("  Surprises worth knowing:");
        System.out.println("    \"72.5F\"  parses to 72.5  - f/F/d/D is a legal type suffix");
        System.out.println("    \" 72.5 \" parses to 72.5  - surrounding whitespace is trimmed");
        System.out.println("    \"\"       throws          - message is \"empty String\", not \"For input string\"");
        System.out.println("    \"72,5\"   throws          - Java does not do European decimal commas");
    }

    static void tryParse(String value) {
        try {
            System.out.printf("  %-10s -> %s%n", "\"" + value + "\"", Double.parseDouble(value));
        } catch (NumberFormatException e) {
            System.out.printf("  %-10s -> NumberFormatException: %s%n", "\"" + value + "\"", e.getMessage());
        }
    }

    /** A tiny class whose constructor refuses to build a half-valid object. */
    static class Station {
        private final String sensorId;
        private final String location;

        Station(String sensorId, String location) {
            this.sensorId = Objects.requireNonNull(sensorId, "sensorId must not be null");
            this.location = Objects.requireNonNull(location, "location must not be null");
        }

        @Override
        public String toString() {
            return "Station " + sensorId + " (" + location + ")";
        }
    }
}

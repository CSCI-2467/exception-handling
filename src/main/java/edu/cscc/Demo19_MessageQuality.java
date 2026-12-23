package edu.cscc;

/**
 * SLIDE 19 - "What a useful error message contains"
 * <p>
 * The most gradeable thing in this unit. Run it and read down the output.
 * <p>
 * Three questions every message must answer:
 *   1. WHERE did it happen?      (row, file, method)
 *   2. WHAT value caused it?
 *   3. WHAT was expected instead?
 * <p>
 * The test: could somebody fix the problem using only your message, WITHOUT reading
 * your source code? If not, it is not finished yet.
 * <p>
 * Notice that the A-grade message is only possible because the exception CARRIES the
 * row number and the sensor id (slide 16). Message quality and exception design are
 * the same problem.
 */
public class Demo19_MessageQuality {

    public static void main(String[] args) {
        int rowNumber = 14;
        String sensorId = "R2";
        double value = 412.0;

        System.out.println("GRADE  MESSAGE");
        System.out.println("-----  --------------------------------------------------------");
        grade("F", "Error");
        grade("D", "Invalid input");
        grade("C", "Invalid temperature");
        grade("B", "Temperature " + value + " is outside -90.0..140.0");
        grade("A", "Row " + rowNumber + ", sensor " + sensorId + ": temperature "
                   + value + " outside -90.0..140.0");

        System.out.println();
        System.out.println("Why each one loses points:");
        System.out.println("  F  says nothing at all");
        System.out.println("  D  which input? what made it invalid?");
        System.out.println("  C  better, but still no value and no location");
        System.out.println("  B  value and valid range. Missing: where it came from");
        System.out.println("  A  where, which sensor, what value, what was expected");

        System.out.println();
        System.out.println("Never put in a message:");
        System.out.println("  - passwords, API keys, personal data (messages end up in log files)");
        System.out.println("  - blame (\"you typed it wrong\")");
        System.out.println("  - raw internals a user cannot act on");

        System.out.println();
        System.out.println("Two readers, often two messages:");
        System.out.println("  user      -> \"That temperature looks wrong. Check sensor R2 on the roof.\"");
        System.out.println("  developer -> \"Row 14, sensor R2: temperature 412.0 outside -90.0..140.0\"");
    }

    static void grade(String letter, String message) {
        System.out.println("  " + letter + "    \"" + message + "\"");
    }
}

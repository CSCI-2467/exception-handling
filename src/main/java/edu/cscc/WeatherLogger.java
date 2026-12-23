package edu.cscc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * THE CAPSTONE. Every idea from the unit, in one program.
 * <p>
 * Run it from the project root:
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLogger                                     (the normal log)
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLogger -Dargs=data/readings-allbad.csv     (every row unusable)
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLogger -Dargs=data/readings-2099-01-01.csv (file does not exist)
 * <p>
 * Every decision in summarize(), named:
 * <p>
 *   Files.readAllLines              slide 14 - one line instead of four
 *   wrap + chain into LogNotFound   slide 17 - callers get a stable type, cause preserved
 *   throws on the signature         slide 13 - a missing log is the CALLER'S decision, not ours
 *   inner try inside the loop       one bad row does not end the whole file
 *   multi-catch for row faults      slide 12 - both failures mean the same thing: skip it
 *   custom type for the range rule  slide 16 - carries the sensor id so we can quarantine
 *   the count == 0 guard            see the long comment below - this one is a real trap
 */
public class WeatherLogger {

    public static DayReport summarize(String path) throws LogNotFoundException {

        List<String> rows;
        try {
            // Slide 14. The java.io version of these three lines is in Demo14_ReadingFiles.
            rows = Files.readAllLines(Path.of(path));
        } catch (NoSuchFileException e) {
            // Slide 17. Pass e as the cause - without it we throw away the only
            // evidence of what actually failed.
            throw new LogNotFoundException(path, e);
        } catch (IOException e) {
            throw new LogNotFoundException(path, e);
        }

        double totalTemp = 0.0;
        double totalHumidity = 0.0;
        int goodReadings = 0;
        int badRows = 0;
        List<String> quarantined = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            String row = rows.get(i);
            int rowNumber = i + 1;
            if (row.isBlank()) {
                continue;
            }

            // The INNER try sits inside the loop on purpose. If it were outside,
            // the first bad row would end the loop and we would lose the whole
            // file's worth of good data. Granularity of a try block is a design
            // decision, and it is invisible unless somebody names it.
            try {
                String[] cols = row.split(",");

                double tempF = Double.parseDouble(cols[1]);   // NumberFormatException
                int humidity = Integer.parseInt(cols[2]);     // ArrayIndexOutOfBoundsException

                if (SensorRangeException.isOutOfRange(tempF)) {
                    throw new SensorRangeException(cols[0], tempF);
                }

                totalTemp += tempF;
                totalHumidity += humidity;
                goodReadings++;

            } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                // Slide 12. Two different failures that mean exactly the same thing
                // to this program: the row is unusable, skip it and keep going.
                badRows++;
                System.out.println("  Row " + rowNumber + " skipped: could not read a reading from \""
                                   + row + "\" (" + e.getClass().getSimpleName() + ")");

            } catch (SensorRangeException e) {
                // Slide 16. A different failure that deserves a different response:
                // the row is readable, the SENSOR is broken.
                badRows++;
                quarantined.add(e.getSensorId());
                System.out.println("  Row " + rowNumber + ": " + e.getMessage()
                                   + " - sensor quarantined");
            }
        }

        // THE TRAP. The slide says "zero readings, then we divide -> ArithmeticException".
        // That is true for INTEGER division. These are doubles, and double division by
        // zero does NOT throw - it quietly produces NaN, which then poisons every
        // calculation downstream and shows up in the report as "NaN F". A silent wrong
        // answer is worse than a loud failure. So we check, explicitly.
        // Demo10_CheckedVsUnchecked shows both halves of this side by side.
        if (goodReadings == 0) {
            return DayReport.noReadings(badRows, quarantined);
        }

        return new DayReport(totalTemp / goodReadings,
                             totalHumidity / goodReadings,
                             goodReadings, badRows, quarantined);
    }

    public static void main(String[] args) {
        String path = (args.length > 0) ? args[0] : "data/readings.csv";
        System.out.println("Reading " + path);

        try {
            DayReport report = summarize(path);
            System.out.println();
            System.out.println(report);

        } catch (LogNotFoundException e) {
            // main() is the right place to handle this: main is the only method that
            // knows whether a missing log is routine or an emergency. summarize()
            // does not, which is exactly why it declares rather than catches.
            System.out.println();
            System.out.println("Could not produce a report: " + e.getMessage());
            System.out.println("  caused by: " + e.getCause());
            System.out.println("  falling back to yesterday's report instead.");
        }
    }
}

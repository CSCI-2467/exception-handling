package edu.cscc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * THE CAPSTONE. Every idea from the unit, in one program.
 * <p>
 * Run it from the project root:
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLoggerNoExceptionHandling                                     (the default log)
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLoggerNoExceptionHandling -Dargs=data/readings-allbad.csv     (every row unusable)
 *   ./mvnw -q compile exec:exec -Ddemo=WeatherLoggerNoExceptionHandling -Dargs=data/readings-2099-01-01.csv (file does not exist)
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
public class WeatherLoggerNoExceptionHandling {

    public static DayReport summarize(String path) throws Exception {

        List<String> rows;
        rows = Files.readAllLines(Path.of(path));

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

            String[] cols = row.split(",");

            double tempF = Double.parseDouble(cols[1]);   // NumberFormatException
            int humidity = Integer.parseInt(cols[2]);     // ArrayIndexOutOfBoundsException

            if (SensorRangeException.isOutOfRange(tempF)) {
                throw new SensorRangeException(cols[0], tempF);
            }

            totalTemp += tempF;
            totalHumidity += humidity;
            goodReadings++;
        }

        if (goodReadings == 0) {
            return DayReport.noReadings(badRows, quarantined);
        }

        return new DayReport(totalTemp / goodReadings,
                             totalHumidity / goodReadings,
                             goodReadings, badRows, quarantined);
    }

    public static void main(String[] args) throws Exception {
        String path = (args.length > 0) ? args[0] : "data/readings.cvs";
        System.out.println("Reading " + path);

        DayReport report = summarize(path);
        System.out.println();
        System.out.println(report);
    }
}

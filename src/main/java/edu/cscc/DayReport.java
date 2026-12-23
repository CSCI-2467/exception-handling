package edu.cscc;

import java.util.ArrayList;
import java.util.List;

/**
 * The result of summarising one day's worth of sensor readings.
 *
 * Nothing exception-related lives here - it is just the value WeatherLogger returns.
 * It is in the project because the alternative (returning a double and using -1 or
 * 0.0 to mean "it went wrong") is exactly the sentinel-value trap from slide 13.
 */
public class DayReport {

    private final double averageTempF;
    private final double averageHumidity;
    private final int goodReadings;
    private final int badRows;
    private final List<String> quarantinedSensors;

    public DayReport(double averageTempF, double averageHumidity,
                     int goodReadings, int badRows, List<String> quarantinedSensors) {
        this.averageTempF = averageTempF;
        this.averageHumidity = averageHumidity;
        this.goodReadings = goodReadings;
        this.badRows = badRows;
        this.quarantinedSensors = new ArrayList<>(quarantinedSensors);
    }

    /** A day where every single row was unusable. See the note in WeatherLogger.summarize(). */
    public static DayReport noReadings(int badRows, List<String> quarantinedSensors) {
        return new DayReport(Double.NaN, Double.NaN, 0, badRows, quarantinedSensors);
    }

    public boolean hasReadings() {
        return goodReadings > 0;
    }

    public double getAverageTempF() {
        return averageTempF;
    }

    public double getAverageHumidity() {
        return averageHumidity;
    }

    public int getGoodReadings() {
        return goodReadings;
    }

    public int getBadRows() {
        return badRows;
    }

    public List<String> getQuarantinedSensors() {
        return new ArrayList<>(quarantinedSensors);
    }

    @Override
    public String toString() {
        if (!hasReadings()) {
            return "DAY REPORT\n"
                 + "  No usable readings at all (" + badRows + " bad rows).\n"
                 + "  Quarantined sensors: " + quarantinedSensors;
        }
        return "DAY REPORT\n"
             + String.format("  Average temperature : %.1f F%n", averageTempF)
             + String.format("  Average humidity    : %.1f %%%n", averageHumidity)
             + "  Good readings       : " + goodReadings + "\n"
             + "  Bad rows skipped    : " + badRows + "\n"
             + "  Quarantined sensors : " + quarantinedSensors;
    }
}

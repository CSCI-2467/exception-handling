package edu.cscc;

/**
 * A reading that is outside what a working sensor can physically report.
 * <p>
 * Unit 10, slide 16 - "Writing your own exception type".
 * <p>
 * Three ideas, all of which you already have from Unit 9:
 *   1. extends Exception   makes this a CHECKED exception. We inherit getMessage(),
 *                          the stack trace, and everything else from Throwable.
 *   2. a constructor       whose only required job is to pass a message up with super(...).
 *   3. fields + getters    the whole reason to write your own type: the exception
 *                          CARRIES the data the caller needs in order to act.
 * <p>
 * The design test: what would a caller want to know about this failure beyond the
 * fact that it happened? Here the answer is "which sensor" and "what value", so
 * those are fields. If the answer had been "nothing", a plain message would do and
 * we would not need a custom type at all.
 */
public class SensorRangeException extends Exception {

    /** Coldest temperature ever recorded on earth is about -128 F. -90 is a safe floor for campus. */
    public static final double MIN_F = -90.0;

    /** Hottest ever recorded is about 134 F. 140 is a safe ceiling. */
    public static final double MAX_F = 140.0;

    private final String sensorId;
    private final double reading;

    public SensorRangeException(String sensorId, double reading) {
        // super(...) sets the message field. FORGET THIS and getMessage() returns
        // null forever, and every log line you ever write reads "null".
        super("Sensor " + sensorId + " reported " + reading
              + " F, outside the valid range " + MIN_F + ".." + MAX_F);
        this.sensorId = sensorId;
        this.reading = reading;
    }

    public String getSensorId() {
        return sensorId;
    }

    public double getReading() {
        return reading;
    }

    /** Convenience check so the range rule lives in exactly one place. */
    public static boolean isOutOfRange(double tempF) {
        return tempF < MIN_F || tempF > MAX_F;
    }
}

package edu.cscc;

/**
 * SLIDE 16 - "Writing your own exception type"
 * <p>
 * Read SensorRangeException.java alongside this. The class itself is Unit 9
 * inheritance with a specific parent - there is no new Java in it.
 * <p>
 * The lesson is the GETTERS, not the class declaration. Ask:
 * <p>
 *   What can the caller do with this that it could not do with a plain Exception
 *   carrying a message?
 * <p>
 * Answer: quarantine the specific sensor, and tell an overheat apart from a freeze.
 * With a plain Exception you would be parsing the sensor id back out of a message
 * string, which breaks the moment somebody edits the message.
 */
public class Demo16_CustomType {

    public static void main(String[] args) {
        validateAndReport("R2", 412.0);    // too hot
        validateAndReport("R5", -175.0);   // too cold
        validateAndReport("R1", 72.5);     // fine
        plainExceptionForComparison();
    }

    static void validateAndReport(String sensorId, double tempF) {
        System.out.println("--- " + sensorId + " reported " + tempF + " F ---");
        try {
            if (SensorRangeException.isOutOfRange(tempF)) {
                throw new SensorRangeException(sensorId, tempF);
            }
            System.out.println("  accepted");

        } catch (SensorRangeException e) {
            System.out.println("  getMessage()  : " + e.getMessage());
            System.out.println("  getSensorId() : " + e.getSensorId());
            System.out.println("  getReading()  : " + e.getReading());

            // THIS is why the type exists. The caller can act on the data.
            if (e.getReading() > SensorRangeException.MAX_F) {
                System.out.println("  ACTION        : overheat alert on " + e.getSensorId());
            } else {
                System.out.println("  ACTION        : freeze warning on " + e.getSensorId());
            }
            System.out.println("  ACTION        : quarantine " + e.getSensorId());
        }
        System.out.println();
    }

    /** What you are stuck with if you do not write your own type. */
    static void plainExceptionForComparison() {
        System.out.println("--- the same failure with a plain Exception ---");
        try {
            throw new Exception("Sensor R2 reported 412.0 F, outside -90.0..140.0");
        } catch (Exception e) {
            System.out.println("  getMessage()  : " + e.getMessage());
            System.out.println("  getSensorId() : does not exist - you would have to");
            System.out.println("                  parse \"R2\" back out of that String,");
            System.out.println("                  and your parser breaks the day somebody");
            System.out.println("                  rewords the message.");
        }
    }
}

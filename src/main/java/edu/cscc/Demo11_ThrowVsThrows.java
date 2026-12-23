package edu.cscc;

import java.util.Scanner;

/**
 * SLIDE 11 - "throw vs. throws"
 * <p>
 * One letter apart, completely different jobs. Both appear in readTemp() below.
 * <p>
 *   throws  - a CLAUSE in the signature. A compile-time promise to callers:
 *             "this method might launch one of these." Does literally nothing
 *             at run time.
 *   throw   - a STATEMENT in the body. Creates an exception object and launches
 *             it right now. Execution stops here and jumps.
 * <p>
 * Mnemonic: throwS is a promiSe. throw is the act.
 * The extra s is on the SIGNATURE, and a signature is a promise to the caller.
 * <p>
 * Try it: delete the "throws SensorRangeException" clause and recompile. It will
 * not compile, because SensorRangeException extends Exception and is therefore
 * checked - that is slide 10's catch-or-specify rule doing its job.
 */
public class Demo11_ThrowVsThrows {

    //                                            vvvvvv  the PROMISE
    public static double readTemp(Scanner in) throws SensorRangeException {
        double tempF = in.nextDouble();

        if (SensorRangeException.isOutOfRange(tempF)) {
            throw new SensorRangeException("R2", tempF);   // <-- the ACT
        }
        return tempF;
    }

    public static void main(String[] args) {
        String[] sensorValues = { "72.5", "412.0", "-200.0" };

        for (String value : sensorValues) {
            Scanner scnr = new Scanner(value);
            try {
                double tempF = readTemp(scnr);
                System.out.println(value + "  -> accepted: " + tempF + " F");
            } catch (SensorRangeException e) {
                System.out.println(value + "  -> rejected: " + e.getMessage());
            }
            scnr.close();
        }
    }
}

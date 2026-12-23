package edu.cscc;

/**
 * SLIDE 12 - "Several handlers: order, and the modern shortcut"
 * <p>
 * PART 1: ORDER. The runtime takes the FIRST catch whose type matches, walking the
 * blocks top to bottom. So the widest net goes LAST. Put catch (Exception e) first
 * and every handler after it is unreachable - and Java refuses to compile
 * unreachable code. See broken/B12_HandlerOrderWrong.java.txt for the exact error.
 * <p>
 * This is not a special exception rule. Java rejects unreachable code everywhere;
 * it is just being applied somewhere new.
 * <p>
 * PART 2: MULTI-CATCH (Java 7+, not in your chapter). One block, several
 * types, separated by |. Use it when two failures genuinely mean the same thing to
 * your program. Do NOT use it when they deserve different messages or different
 * recovery - combining them because it is shorter is how error messages become
 * useless.
 * <p>
 * Two rules on the pipe:
 *   - the types must not be in a subtype relationship with each other (compile error)
 *   - e is effectively final inside the block - you cannot reassign it
 */
public class Demo12_Handlers {

    public static void main(String[] args) {
        String[] rows = {
            "R1,72.5,44",    // fine
            "R3,ERR,41",     // NumberFormatException  - temperature is not a number
            "R6,70.9",       // ArrayIndexOutOfBounds  - no humidity column at all
            "R7,69.4,high"   // NumberFormatException  - humidity is not a number
        };

        for (String row : rows) {
            parse(row);
        }
    }

    static void parse(String row) {
        try {
            String[] cols = row.split(",");
            double tempF = Double.parseDouble(cols[1]);
            int humidity = Integer.parseInt(cols[2]);
            System.out.println(row + "  -> " + cols[0] + ": " + tempF + " F, " + humidity + "%");
        }
        // MOST SPECIFIC FIRST. Two unrelated types, one handler, because both mean
        // exactly the same thing here: this row is unusable, skip it.
        catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println(row + "  -> skipped (" + e.getClass().getSimpleName() + ")");
        }
        // WIDEST NET LAST. In real code this block is usually a mistake (see slide 18),
        // but if you write one, it goes here or the program will not compile.
        catch (Exception e) {
            System.out.println(row + "  -> unexpected: " + e);
        }
    }
}

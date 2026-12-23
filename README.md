# CSCI-2467 Unit 10 — Exception Handling

Companion source for the one-hour lecture deck
(`Unit10 Exception Handling.pptx`).

Every demo is a complete, runnable program built on the same system: the **Campus
Weather Station**. Sensors on the roof write `readings.txt` log files, `WeatherLogger`
parses and validates them, and a daily report comes out the other end. Everything
that can go wrong in that pipeline is an exception in this unit.

---

## The data file

`data/readings.csv` has no header row. Three comma-separated fields per line:

```
R1,72.5,44      <- sensor id, temperature in F, humidity in %
R3,ERR,41       <- this sensor wrote three letters, not a number
R6,70.9         <- no humidity column at all on this row
```

`ERR` is literally the text `ERR` — a failing sensor writes those three characters
where a number should be, the way a cheap thermometer displays `Err`.
`Double.parseDouble("ERR")` throws `NumberFormatException`. Nothing clever about it.

---

## Requirements

**JDK 17 or newer.** The project compiles for Java 17 (`maven.compiler.release` in
`pom.xml`).

You do **not** need to install Maven. The project includes the Maven wrapper
(`mvnw` / `mvnw.cmd`), which downloads the right Maven version (3.9.16) the first
time you run it.

Two things the code uses need a JDK newer than 8:

| Feature | Needs | Used in |
|---|---|---|
| `Path.of(...)` | Java 11 (`Paths.get(...)` on Java 7–10) | `Demo14`, `Demo15`, `WeatherLogger` |
| Helpful `NullPointerException` messages | Java 15 | `Demo05` |

---

## Running it

**Run from the project root.** The demos use relative paths like `data/readings.csv`.
"File not found" almost always means the working directory is wrong.

Run any demo with the Maven wrapper. `-Ddemo=` takes the class name from the slide
map below, and `-Dargs=` (optional) passes arguments to the program:

```
./mvnw -q compile exec:exec -Ddemo=Demo06_TryCatch
./mvnw -q compile exec:exec -Ddemo=WeatherLogger
./mvnw -q compile exec:exec -Ddemo=WeatherLogger -Dargs=data/readings-allbad.csv
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.

To just compile everything, or to run the tests:

```
./mvnw -q compile
./mvnw test
```

A demo that crashes on purpose (`Demo05_Unhandled`) prints its stack trace and
nothing else; the build is set up not to add Maven's own error output on top.

---

## Slide → file map

| Slide | Topic | File |
|---|---|---|
| 3 | The running example | `data/readings.csv`, `WeatherLogger.java` |
| 5 | Reading a stack trace + helpful NPE | `Demo05_Unhandled.java` |
| 6 | `try` / `catch` anatomy, the two paths | `Demo06_TryCatch.java` |
| 7 | **The Scanner trap** | `Demo07_ScannerTrap.java` |
| 9 | The family tree | (no code — diagram only) |
| 10 | Checked vs unchecked | `Demo10_CheckedVsUnchecked.java`, `broken/B10_*` |
| 11 | `throw` vs `throws` | `Demo11_ThrowVsThrows.java` |
| 12 | Handler order + multi-catch | `Demo12_Handlers.java`, `broken/B12_*` |
| 13 | **Where should this be handled?** | `Demo13_WhereToHandle.java` |
| 14 | Files, the modern way | `Demo14_ReadingFiles.java` |
| 15 | `finally` vs try-with-resources | `Demo15_Cleanup.java` |
| 16 | Writing your own exception type | `SensorRangeException.java`, `Demo16_CustomType.java` |
| 17 | Chaining — don't lose the cause | `LogFormatException.java`, `Demo17_Chaining.java` |
| 18 | Four anti-patterns | `Demo18_AntiPatterns.java` |
| 19 | Error-message quality | `Demo19_MessageQuality.java` |
| 20 | Modern Java toolkit | `Demo20_ModernToolkit.java` |
| 22 | Exit ticket | `lab/HumidityLab.java` |
| — | The capstone: all of it at once | `WeatherLogger.java` |

---

## The three live demos

**Slide 5 — `Demo05_Unhandled`.** Crashes on purpose. Read the trace in three moves:
what broke (the type), where it broke (the last line naming a file *you* wrote), how
it got there (the frames between). Have students confirm they see the
`because "station" is null` line; if they don't, their JDK is older than 15 and that
is worth fixing in week 10 rather than week 14.

**Slide 7 — `Demo07_ScannerTrap`.** Let the broken loop scroll before you explain it.
The guard stops it at 20 attempts; the real bug has no guard, which is why it hangs.

**Slide 10 — the compiler error.** Copy the code from
`broken/B10_CheckedNotHandled.java.txt` (below its dashed line) into
`src/main/java/B10_CheckedNotHandled.java` and run `./mvnw -q compile`. Read the
message out loud —
*"unreported exception IOException; must be caught or declared to be thrown"* — because
they will see that text hundreds of times. Delete it again afterwards.

---


## Expected output

`./mvnw -q compile exec:exec -Ddemo=WeatherLogger`

```
Reading data/readings.csv
  Row 3 skipped: could not read a reading from "R3,ERR,41" (NumberFormatException)
  Row 4 skipped: could not read a reading from "R4,,52" (NumberFormatException)
  Row 5: Sensor R5 reported 412.0 F, outside the valid range -90.0..140.0 - sensor quarantined
  Row 6 skipped: could not read a reading from "R6,70.9" (ArrayIndexOutOfBoundsException)

DAY REPORT
  Average temperature : 71.2 F
  Average humidity    : 47.0 %
  Good readings       : 3
  Bad rows skipped    : 4
  Quarantined sensors : [R5]
```

`./mvnw -q compile exec:exec -Ddemo=WeatherLogger -Dargs=data/readings-2099-01-01.csv`

```
Reading data/readings-2099-01-01.csv

Could not produce a report: No weather log could be read at "data/readings-2099-01-01.csv"
  caused by: java.nio.file.NoSuchFileException: data/readings-2099-01-01.csv
  falling back to yesterday's report instead.
```

---

## Three things in here that are not on the slides

**`Double.parseDouble("72.5F")` parses to `72.5`.** The trailing `f`/`F`/`d`/`D` is a
legal float-type suffix in Java's floating-point literal grammar, so `parseDouble`
accepts it. If you have ever used `"72.5F"` as an example of a *bad* value, it isn't
one. `Demo20_ModernToolkit` prints the whole table of what `parseDouble` does and
does not accept; the data files use `ERR` and an empty field instead.

**Double division by zero does not throw.** `7.0 / 0` is `Infinity`, `0.0 / 0` is
`NaN`, and neither raises an exception — only *integer* division does. A silent `NaN`
then propagates through every calculation downstream and shows up in the report as
`NaN F`, which is worse than a loud failure. `WeatherLogger.summarize()` guards with
an explicit `count == 0` check and says why in a comment;
`Demo10_CheckedVsUnchecked` shows both halves side by side. Worth five minutes of
class time.

**`finally` with a manual `close()` needs a null check.** If the `Scanner`
constructor itself throws, the variable was never assigned, and `close()` on `null`
throws a `NullPointerException` from inside your own cleanup code.
`Demo15_Cleanup.theFinallyWay()` has it with a comment explaining why.

---
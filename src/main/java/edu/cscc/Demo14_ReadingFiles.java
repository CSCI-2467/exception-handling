package edu.cscc;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

/**
 * SLIDE 14 - "Files, the modern way"
 * <p>
 * Both of these are correct Java. One is from 1996 and is what your chapter uses;
 * the other arrived in Java 7 and is what every codebase written in the last decade
 * uses. Pronounced "N-I-O", short for new I/O - a joke the Java community has made
 * its peace with.
 * <p>
 *   java.io        FileInputStream + Scanner, you close it yourself,
 *                  a missing file arrives as FileNotFoundException
 *   java.nio.file  Path + Files, one line, nothing to close,
 *                  a missing file arrives as NoSuchFileException
 * <p>
 * Both FileNotFoundException and NoSuchFileException are CHECKED and both extend
 * IOException, so catch (IOException e) catches either one. That is the hierarchy
 * from slide 9 doing real work.
 * <p>
 * This does NOT replace Scanner. Scanner is still the right tool for System.in and
 * for token-by-token parsing. Files.readAllLines is the right tool for pulling a
 * whole file into memory, which is what most labs actually need.
 * <p>
 * Path.of(...) is Java 11. On an older JDK the spelling is Paths.get(...).
 */
public class Demo14_ReadingFiles {

    public static void main(String[] args) {
        String path = (args.length > 0) ? args[0] : "data/readings.csv";

        oldWay(path);
        newWay(path);
        streamWay(path);
        newWay("data/readings-2099-01-01.csv");   // this file does not exist
    }

    /** What the chapter shows you. Four lines of plumbing, and you must not forget close(). */
    static void oldWay(String path) {
        System.out.println("=== java.io ===");
        try {
            FileInputStream fs = new FileInputStream(path);
            Scanner f = new Scanner(fs);
            int lines = 0;
            while (f.hasNextLine()) {
                f.nextLine();
                lines++;
            }
            f.close();                                   // and do not forget it
            System.out.println("  read " + lines + " lines");
        } catch (FileNotFoundException e) {
            System.out.println("  FileNotFoundException: " + e.getMessage());
        }
    }

    /** What you will write today. */
    static void newWay(String path) {
        System.out.println("=== java.nio.file ===");
        try {
            List<String> rows = Files.readAllLines(Path.of(path));
            System.out.println("  read " + rows.size() + " lines");
            System.out.println("  first row: " + rows.get(0));
        } catch (NoSuchFileException e) {
            // A subclass of IOException, so the catch below would also have caught it.
            // Catching it separately lets us say something more useful.
            System.out.println("  NoSuchFileException: there is no file at " + e.getFile());
        } catch (IOException e) {
            System.out.println("  IOException: " + e.getMessage());
        }
    }

    /**
     * Files.lines() hands back a Stream you MUST close, so it goes in
     * try-with-resources. Files.readAllLines() loads the whole file into memory;
     * Files.lines() does not, which matters once the file is large.
     */
    static void streamWay(String path) {
        System.out.println("=== java.nio.file, streaming ===");
        try (Stream<String> lines = Files.lines(Path.of(path))) {
            long usable = lines.filter(row -> !row.isBlank()).count();
            System.out.println("  " + usable + " non-blank rows");
        } catch (IOException e) {
            System.out.println("  IOException: " + e.getMessage());
        }
    }
}

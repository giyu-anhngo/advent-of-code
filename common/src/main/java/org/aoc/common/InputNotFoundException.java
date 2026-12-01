package org.aoc.common;

/** Thrown when {@code inputs/dayNN*.txt} is not on the classpath of the year module. */
public class InputNotFoundException extends RuntimeException {
    public InputNotFoundException(String path) {
        super("Input file not found: src/main/resources/" + path);
    }
}

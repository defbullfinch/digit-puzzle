package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        List<String> parts = new ArrayList<>(Files.readAllLines(Path.of("source.txt")));

        String current = parts.remove(0);
        StringBuilder result = new StringBuilder(current);
        int count = 1;

        while (true) {
            String end = current.substring(current.length() - 2);
            String next = null;

            for (String part : parts) {
                if (part.startsWith(end)) {
                    next = part;
                    break;
                }
            }

            if (next == null) {
                break;
            }

            parts.remove(next);
            result.append(next.substring(2));
            current = next;
            count++;
        }

        System.out.println("використано пазлів: " + count);
        System.out.println("довжина: " + result.length());
        System.out.println(result);
    }
}
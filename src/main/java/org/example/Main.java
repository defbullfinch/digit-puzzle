package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        List<String> all = Files.readAllLines(Path.of("source.txt"));

        String best = "";
        int bestCount = 0;

        for (int i = 0; i < all.size(); i++) {
            List<String> parts = new ArrayList<>(all);
            String current = parts.remove(i);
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

            if (result.length() > best.length()) {
                best = result.toString();
                bestCount = count;
            }
        }

        System.out.println("puzzles used: " + bestCount);
        System.out.println("total length: " + best.length());
        System.out.println(best);
    }
}
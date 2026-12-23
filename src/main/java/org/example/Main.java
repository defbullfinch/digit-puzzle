package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    static List<String> parts;
    static boolean[] used;
    static StringBuilder current = new StringBuilder();
    static String best = "";

    public static void main(String[] args) throws IOException {
        parts = Files.readAllLines(Path.of("source.txt"));
        used = new boolean[parts.size()];

        for (int i = 0; i < parts.size(); i++) {
            search(i, 1);
        }

        System.out.println("length: " + best.length());
        System.out.println(best);
    }

    static void search(int i, int count) {
        String part = parts.get(i);
        int oldLength = current.length();

        used[i] = true;
        current.append(oldLength == 0 ? part : part.substring(2));

        if (current.length() > best.length()) {
            best = current.toString();
            System.out.println("puzzles used: " + count + ", total length: " + best.length());
            System.out.println(best);
        }

        String end = part.substring(part.length() - 2);

        for (int j = 0; j < parts.size(); j++) {
            if (!used[j] && parts.get(j).startsWith(end)) {
                search(j, count + 1);
            }
        }

        current.setLength(oldLength);
        used[i] = false;
    }
}
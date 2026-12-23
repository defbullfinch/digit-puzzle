package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    static List<String> parts;
    static Map<String, List<Integer>> byStart = new HashMap<>();
    static boolean[] used;
    static StringBuilder current = new StringBuilder();
    static String best = "";
    static int count = 0;
    static int bestCount = 0;

    public static void main(String[] args) throws IOException {
        parts = Files.readAllLines(Path.of("source.txt")).stream()
                .map(String::strip)
                .filter(s -> !s.isEmpty())
                .toList();
        used = new boolean[parts.size()];

        for (int i = 0; i < parts.size(); i++) {
            String start = parts.get(i).substring(0, 2);
            byStart.computeIfAbsent(start, k -> new ArrayList<>()).add(i);
        }

        for (int i = 0; i < parts.size(); i++) {
            dfs(i);
        }
        System.out.println("\n--------------the best result--------------------");
        System.out.println("puzzles used: " + bestCount);
        System.out.println("length: " + best.length());
        System.out.println(best);
    }

    static void dfs(int i) {
        String part = parts.get(i);
        int oldLength = current.length();

        used[i] = true;
        count++;
        current.append(oldLength == 0 ? part : part.substring(2));

        if (current.length() > best.length()) {
            bestCount = count;
            best = current.toString();
            System.out.println("puzzles used: " + bestCount + ", length: " + best.length());
            System.out.println(best);
        }
            String end = part.substring(part.length() - 2);
            for (int next : byStart.getOrDefault(end, List.of())) {
                if (!used[next]) dfs(next);
            }

        current.setLength(oldLength);
        used[i] = false;
        count--;
    }
}
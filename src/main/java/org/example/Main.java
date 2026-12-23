package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    static String[] parts;
    static int[] addLen;
    static int[][] adj;
    static boolean[] used;
    static int[] path, bestPath;
    static int count = 0, bestCount = 0, bestLen = 0;

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "source.txt");

        if (!Files.isRegularFile(file)) {
            System.out.println("File not found: " + file.toAbsolutePath());
            return;
        }

        parts = Files.readAllLines(file).stream()
                .map(s -> s.replace("\uFEFF", "").strip())
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);

        if (parts.length == 0) {
            System.out.println("File is empty");
            return;
        }

        for (String p : parts) {
            if (!p.matches("[0-9]{2,}")) {
                System.out.println("Invalid fragment: " + p);
                return;
            }
        }
        int n = parts.length;
        used = new boolean[n];
        path = new int[n];
        bestPath = new int[n];
        addLen = new int[n];

        Map<String, List<Integer>> byStart = new HashMap<>();
        for (int i = 0; i < n; i++) {
            addLen[i] = parts[i].length() - 2;
            byStart.computeIfAbsent(parts[i].substring(0, 2), k -> new ArrayList<>()).add(i);
        }

        adj = new int[n][];
        for (int i = 0; i < n; i++) {
            String end = parts[i].substring(parts[i].length() - 2);
            List<Integer> list = byStart.getOrDefault(end, List.of());
            adj[i] = list.stream().mapToInt(Integer::intValue).toArray();
        }

        for (int i = 0; i < n; i++) {
            dfs(i, parts[i].length());
        }

        System.out.println("\n--------------the best result--------------------");
        System.out.println("puzzles used: " + bestCount);
        System.out.println("length: " + bestLen);
        System.out.println(buildResult());
    }

    static void dfs(int i, int len) {
        used[i] = true;
        path[count++] = i;

        if (len > bestLen) {
            bestLen = len;
            bestCount = count;
            System.arraycopy(path, 0, bestPath, 0, count);
            System.out.println("puzzles used: " + bestCount + ", length: " + bestLen);
            System.out.println(buildResult());
        }

        for (int next : adj[i]) {
            if (!used[next]) dfs(next, len + addLen[next]);
        }

        count--;
        used[i] = false;
    }

    static String buildResult() {
        StringBuilder sb = new StringBuilder(bestLen);
        for (int i = 0; i < bestCount; i++) {
            String p = parts[bestPath[i]];
            sb.append(i == 0 ? p : p.substring(2));
        }
        return sb.toString();
    }
}
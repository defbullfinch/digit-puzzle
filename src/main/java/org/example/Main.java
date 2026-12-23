package org.example;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class Main {
    record Arc(int from, int to, int weight) {}

    static final int S = 100, T = 101, NODES = 102;   // 00..99 плюс службові початок і кінець
    static List<String> parts;
    static final List<Arc> arcs = new ArrayList<>();   // спочатку фрагменти, потім службові дуги
    static int n;                                      // кількість фрагментів
    static int bestLength = 0;                         // сума ваг найкращого ланцюжка
    static List<Integer> bestEdges = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        Path file = Path.of(args.length > 0 ? args[0] : "source.txt");
        if (!Files.isRegularFile(file)) {
            System.out.println("File not found: " + file.toAbsolutePath());
            return;
        }
        parts = Files.readAllLines(file).stream()
                .map(line -> line.replace("\uFEFF", "").strip())   // прибираємо BOM і пробіли
                .filter(line -> !line.isEmpty())
                .toList();
        for (String p : parts) {
            if (!p.matches("[0-9]{2,}")) {
                System.out.println("Invalid fragment (digits only, at least two): " + p);
                return;
            }
        }
        if (parts.isEmpty()) {
            System.out.println("The file is empty");
            return;
        }
        n = parts.size();

        for (String p : parts) {
            int from = Integer.parseInt(p.substring(0, 2));
            int to = Integer.parseInt(p.substring(p.length() - 2));
            arcs.add(new Arc(from, to, p.length() - 2));   // вага = скільки цифр додає
        }
        for (int v = 0; v < 100; v++) {
            arcs.add(new Arc(S, v, 0));
            arcs.add(new Arc(v, T, 0));
        }
        arcs.add(new Arc(T, S, 0));                        // дозволяє один старт і один фініш

        solve(new int[arcs.size()]);

        if (bestEdges.isEmpty()) bestEdges = List.of(0);   // усі фрагменти двоцифрові й не з'єднуються
        String result = build(bestEdges);
        System.out.println("Fragments used: " + bestEdges.size() + " of " + n + ", length: " + result.length());
        System.out.println(result);
    }

    // state: 0 - вільна, 1 - обов'язково в ланцюжку, -1 - заборонена
    static void solve(int[] state) {
        boolean[] used = relax(state);
        if (used == null) return;                          // таких ланцюжків немає

        int length = 0;
        for (int i = 0; i < n; i++) if (used[i]) length += arcs.get(i).weight;
        if (length <= bestLength) return;                  // кращого за рекорд уже не вийде

        int[] group = new int[100];
        for (int v = 0; v < 100; v++) group[v] = v;
        for (int i = 0; i < n; i++) {
            if (used[i]) group[find(group, arcs.get(i).from)] = find(group, arcs.get(i).to);
        }
        Map<Integer, Integer> size = new HashMap<>();
        for (int i = 0; i < n; i++) {
            if (used[i]) size.merge(find(group, arcs.get(i).from), 1, Integer::sum);
        }

        if (size.size() == 1) {                            // усе зв'язане - це справжній ланцюжок
            bestLength = length;
            bestEdges = new ArrayList<>();
            for (int i = 0; i < n; i++) if (used[i]) bestEdges.add(i);
            return;
        }

        // розв'язок розпався на частини: розбираємо випадки для найменшої
        int small = Collections.min(size.entrySet(), Map.Entry.comparingByValue()).getKey();
        boolean[] inside = new boolean[100];
        for (int v = 0; v < 100; v++) inside[v] = find(group, v) == small;

        int[] next = state.clone();
        for (int i = 0; i < n; i++) {                      // ланцюжок виходить із частини по дузі i
            boolean border = inside[arcs.get(i).from] != inside[arcs.get(i).to];
            if (border && next[i] == 0) {
                next[i] = 1;
                solve(next.clone());
                next[i] = -1;
            }
        }
        for (int i = 0; i < n; i++) {                      // ланцюжок не виходить: увесь всередині або зовні
            if (inside[arcs.get(i).from] != inside[arcs.get(i).to] && next[i] == 1) return;
        }
        for (boolean keepInside : new boolean[]{true, false}) {
            int[] branch = next.clone();
            boolean possible = true;
            for (int i = 0; i < n; i++) {
                boolean in = inside[arcs.get(i).from] && inside[arcs.get(i).to];
                if (in != keepInside) {
                    if (branch[i] == 1) possible = false;
                    branch[i] = -1;
                }
            }
            if (possible) solve(branch);
        }
    }

    // Найдовший набір фрагментів, де в кожній вершині входів стільки ж, скільки виходів
    static boolean[] relax(int[] state) {
        boolean[] used = new boolean[arcs.size()];
        int[] excess = new int[NODES];                     // виходи мінус входи
        for (int i = 0; i < n; i++) {
            if (state[i] >= 0) {                           // спочатку беремо все, що можна
                used[i] = true;
                excess[arcs.get(i).from]++;
                excess[arcs.get(i).to]--;
            }
        }

        while (true) {
            int[] dist = new int[NODES];
            int[] via = new int[NODES];
            Arrays.fill(dist, Integer.MAX_VALUE);
            Arrays.fill(via, -1);
            boolean any = false;
            for (int v = 0; v < NODES; v++) {
                if (excess[v] > 0) { dist[v] = 0; any = true; }
            }
            if (!any) return used;                         // усе збалансовано

            // Беллман-Форд: найдешевший спосіб прибрати один зайвий вихід
            boolean changed = true;
            while (changed) {
                changed = false;
                for (int i = 0; i < arcs.size(); i++) {
                    if (state[i] != 0) continue;
                    Arc a = arcs.get(i);
                    int x = used[i] ? a.from : a.to;
                    int y = used[i] ? a.to : a.from;
                    int cost = used[i] ? a.weight : -a.weight;
                    if (dist[x] != Integer.MAX_VALUE && dist[x] + cost < dist[y]) {
                        dist[y] = dist[x] + cost;
                        via[y] = i;
                        changed = true;
                    }
                }
            }

            int target = -1;
            for (int v = 0; v < NODES; v++) {
                if (excess[v] < 0 && dist[v] != Integer.MAX_VALUE
                        && (target < 0 || dist[v] < dist[target])) target = v;
            }
            if (target < 0) return null;

            excess[target]++;
            int v = target;
            while (via[v] >= 0) {
                int i = via[v];
                Arc a = arcs.get(i);
                int previous = used[i] ? a.from : a.to;
                used[i] = !used[i];
                v = previous;
            }
            excess[v]--;
        }
    }

    static int find(int[] group, int v) {
        while (group[v] != v) v = group[v] = group[group[v]];
        return v;
    }

    // Розставляємо вибрані фрагменти по порядку (ейлерів шлях)
    static String build(List<Integer> edges) {
        if (edges.isEmpty()) return "";
        Map<Integer, Deque<Integer>> out = new HashMap<>();
        int[] balance = new int[100];
        for (int i : edges) {
            out.computeIfAbsent(arcs.get(i).from, k -> new ArrayDeque<>()).add(i);
            balance[arcs.get(i).from]++;
            balance[arcs.get(i).to]--;
        }
        int start = arcs.get(edges.get(0)).from;
        for (int v = 0; v < 100; v++) if (balance[v] > 0) start = v;

        Deque<Integer> vertices = new ArrayDeque<>(List.of(start));
        Deque<Integer> taken = new ArrayDeque<>();
        List<Integer> order = new ArrayList<>();
        while (!vertices.isEmpty()) {
            Deque<Integer> next = out.get(vertices.peek());
            if (next != null && !next.isEmpty()) {
                int i = next.poll();
                taken.push(i);
                vertices.push(arcs.get(i).to);
            } else {
                vertices.pop();
                if (!taken.isEmpty()) order.add(taken.pop());
            }
        }
        Collections.reverse(order);

        StringBuilder result = new StringBuilder(parts.get(order.get(0)));
        for (int k = 1; k < order.size(); k++) result.append(parts.get(order.get(k)).substring(2));
        return result.toString();
    }
}
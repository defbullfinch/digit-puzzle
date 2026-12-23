# Digit Puzzle

Java solution for the "longest one-line digit puzzle" task.

## Task

There is a set of digit fragments. Two fragments can be joined if the last two digits
of the first are equal to the first two digits of the second. The shared digits are
written once. Each fragment can be used only once. The goal is to build the longest
possible sequence.

```
248460 + 608017 + 177092 = 24846080177092
```

## Approach

The fragments form a directed graph:

- vertices are two-digit numbers (`00`-`99`);
- each fragment is an edge from its first two digits to its last two digits.

The task becomes a search for the longest path that uses each edge at most once.

It is solved with recursive depth-first search and backtracking, starting from every
fragment in turn. The program tries all possible chains, so if it finishes, the result
is the longest one. The number of chains grows exponentially, so for large inputs
the full search may not finish in reasonable time.

## History

| Version | Result |
|---|---|
| Greedy, first matching fragment | 8 fragments |
| Depth-first search with backtracking | 67 fragments, length 270 |

## Run

You need only a free JDK, version 16 or newer (for example
[Eclipse Temurin](https://adoptium.net/)). No third-party libraries are used.

Put a file named `source.txt` (one fragment per line, digits only) in the project root,
then run from the project root:

```bash
javac -encoding UTF-8 -d out src/main/java/org/example/Main.java
java -cp out org.example.Main
```

To solve another set, replace the contents of `source.txt`.

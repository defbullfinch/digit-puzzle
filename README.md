# Digit Puzzle

Java solution for the "longest one-line digit puzzle" task.

## Task

Two fragments can be joined if the last two digits of one match the first two digits
of the next. The matching digits are written once. Each fragment is used only once.

```
248460 + 608017 + 177092 = 24846080177092
```

## Method

Fragments are edges of a directed graph, two-digit numbers are vertices.
The program searches for the longest path with depth-first search and backtracking.

## Run

You need JDK 16 or newer. From the project root:

```bash
javac -encoding UTF-8 -d out src/main/java/org/example/Main.java
java -cp out org.example.Main source.txt
```

The file must contain one fragment per line, digits only, at least two digits.
You can pass any other file name instead of `source.txt`.

## Output

Each new best result is printed during the search, so you can stop the program
at any time. The result is guaranteed to be the longest only if the program
finishes by itself. On large inputs this may take too long.

Best result found on the task file: 67 fragments, length 270.
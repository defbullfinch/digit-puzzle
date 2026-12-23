package org.example;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws IOException {
        List<String> parts = Files.readAllLines(Path.of("source.txt"));

        System.out.println("всього строчек: " + parts.size());
        System.out.println(parts);
    }
}
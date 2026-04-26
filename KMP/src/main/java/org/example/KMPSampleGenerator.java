package org.example;

import java.io.*;
import java.util.*;

public class KMPSampleGenerator {
    private static final Random RANDOM = new Random();
    // Алфавит из 5 символов - высокая вероятность совпадений
    private static final String ALPHABET = "ABCDE";

    // Генерация случайной строки заданной длины
    private static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int idx = RANDOM.nextInt(ALPHABET.length());
            sb.append(ALPHABET.charAt(idx));
        }
        return sb.toString();
    }

    // Генерация строк с длиной от min до max (равномерное распределение)
    private static String randomStringRange(int minLen, int maxLen) {
        int length = minLen + RANDOM.nextInt(maxLen - minLen + 1);
        return randomString(length);
    }

    // Сохранение списка строк в файл
    private static void writeStringsToFile(List<String> lines, String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    // Сохранение паттернов в файл
    private static void writePatternsToFile(List<String> patterns, String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (String p : patterns) {
                writer.write(p);
                writer.newLine();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        final int NUM_LINES = 100;
        final int MIN_LEN = 100;
        final int MAX_LEN = 10_000;

        // 1. Генерация 100 случайных строк
        System.out.println("Generating " + NUM_LINES + " random lines...");
        List<String> lines = new ArrayList<>(NUM_LINES);
        for (int i = 0; i < NUM_LINES; i++) {
            lines.add(randomStringRange(MIN_LEN, MAX_LEN));
        }

        // Сохраняем основной файл с текстом
        String textFileName = "test_data.txt";
        writeStringsToFile(lines, textFileName);
        System.out.println("Text file written to " + textFileName);

        // 2. Создание паттернов разной длины (2 гарантированных + 1 случайный)
        List<String> patterns = new ArrayList<>();

        // Паттерн 1: длина 5 (короткий) - извлекаем из случайной строки
        String randomLine = lines.get(RANDOM.nextInt(NUM_LINES));
        int pos1 = RANDOM.nextInt(randomLine.length() - 5 + 1);
        String pattern1 = randomLine.substring(pos1, pos1 + 5);
        patterns.add(pattern1);
        System.out.println("Pattern of length 5 (guaranteed to exist) added.");

        // Паттерн 2: длина 15 (средний) - извлекаем из другой случайной строки
        randomLine = lines.get(RANDOM.nextInt(NUM_LINES));
        // Если длина строки меньше 15, берём первую строку, которая подходит
        while (randomLine.length() < 15) {
            randomLine = lines.get(RANDOM.nextInt(NUM_LINES));
        }
        int pos2 = RANDOM.nextInt(randomLine.length() - 15 + 1);
        String pattern2 = randomLine.substring(pos2, pos2 + 15);
        patterns.add(pattern2);
        System.out.println("Pattern of length 15 (guaranteed to exist) added.");

        // Дополнительный паттерн, который почти гарантированно встретится из-за малого алфавита
        // Например, "AAAAA" - очень высокая вероятность
        String highProbPattern = "AAAAA";
        patterns.add(highProbPattern);
        System.out.println("Pattern \"AAAAA\" added (very high probability to appear).");

        // Сохраняем паттерны в файл
        String patternFileName = "patterns.txt";
        writePatternsToFile(patterns, patternFileName);
        System.out.println("Patterns written to " + patternFileName);

        // Выводим паттерны в консоль
        System.out.println("\n===== PATTERNS FOR TESTING =====");
        for (int i = 0; i < patterns.size(); i++) {
            System.out.printf("%d. (length %d): %s%n", i+1, patterns.get(i).length(), patterns.get(i));
        }
        System.out.println("\nReady for KMP testing.");
    }
}
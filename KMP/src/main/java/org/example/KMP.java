package org.example;

import java.io.*;
import java.util.*;

public class KMP {
    private static long comparisons = 0;

    private static void resetComparisons() {
        comparisons = 0;
    }

    private static int[] computePrefixFunction(String pattern) {
        int m = pattern.length();
        int[] pi = new int[m];
        int k = 0;
        for (int i = 1; i < m; i++) {
            while (k > 0) {
                comparisons++;
                if (pattern.charAt(k) != pattern.charAt(i)) {
                    k = pi[k - 1];
                } else {
                    break;
                }
            }
            comparisons++;
            if (pattern.charAt(k) == pattern.charAt(i)) {
                k++;
            }
            pi[i] = k;
        }
        return pi;
    }

    private static List<Integer> kmpSearch(String text, String pattern, int[] pi) {
        List<Integer> occurrences = new ArrayList<>();
        int n = text.length();
        int m = pattern.length();
        if (m > n) return occurrences;

        int k = 0;
        for (int i = 0; i < n; i++) {
            while (k > 0) {
                comparisons++;
                if (pattern.charAt(k) != text.charAt(i)) {
                    k = pi[k - 1];
                } else {
                    break;
                }
            }
            comparisons++;
            if (pattern.charAt(k) == text.charAt(i)) {
                k++;
            }
            if (k == m) {
                occurrences.add(i - m + 1);
                k = pi[k - 1];
            }
        }
        return occurrences;
    }

    public static void main(String[] args) throws IOException {
        String[] patterns = {
                "ABC",
                "AABABABABABABABABAABABBABABABABABAABBA",
                "AAAAA"
        };

        List<String> texts = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("test_data.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                texts.add(line);
            }
        }

        for (int idx = 0; idx < patterns.length; idx++) {
            String pattern = patterns[idx];

            resetComparisons();
            int[] pi = computePrefixFunction(pattern);
            long prefixComps = comparisons;

            String timeFile = "time_pattern" + (idx+1) + ".txt";
            String iterFile = "iter_pattern" + (idx+1) + ".txt";

            try (BufferedWriter tw = new BufferedWriter(new FileWriter(timeFile));
                 BufferedWriter iw = new BufferedWriter(new FileWriter(iterFile))) {

                for (String text : texts) {
                    int textLen = text.length();
                    resetComparisons();
                    long start = System.nanoTime();
                    List<Integer> occ = kmpSearch(text, pattern, pi);
                    long end = System.nanoTime();
                    double durationNs = (end - start) / 1_000_000.0;
                    long searchComps = comparisons;

                    tw.write(String.format("%.6f\t%d", durationNs, textLen));
                    tw.newLine();
                    iw.write(searchComps + "    " + textLen);
                    iw.newLine();
                }
            }
        }
    }
}
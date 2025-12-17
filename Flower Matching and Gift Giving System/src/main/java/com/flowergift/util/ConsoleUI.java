package com.flowergift.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    public static class Color {
        public static boolean enabled = true;
        public static String reset() { return enabled ? "\u001B[0m" : ""; }
        public static String green() { return enabled ? "\u001B[32m" : ""; }
        public static String red() { return enabled ? "\u001B[31m" : ""; }
        public static String yellow() { return enabled ? "\u001B[33m" : ""; }
        public static String blue() { return enabled ? "\u001B[34m" : ""; }
        public static String cyan() { return enabled ? "\u001B[36m" : ""; }
        public static String magenta() { return enabled ? "\u001B[35m" : ""; }
        public static String bold() { return enabled ? "\u001B[1m" : ""; }
    }

    private final Scanner scanner;

    public ConsoleUI(Scanner scanner) {
        this.scanner = scanner;
    }

    public void println(String s) {
        System.out.println(s);
    }

    public void print(String s) {
        System.out.print(s);
    }

    public String promptString(String prompt) {
        System.out.print(prompt);
        String v = scanner.nextLine();
        while (v == null || v.trim().isEmpty()) {
            System.out.print(prompt);
            v = scanner.nextLine();
        }
        return v.trim();
    }

    public int promptInt(String prompt, int min, int max) {
        System.out.print(prompt);
        while (true) {
            String s = scanner.nextLine();
            try {
                int v = Integer.parseInt(s.trim());
                if (v < min || v > max) {
                    System.out.print(prompt);
                    continue;
                }
                return v;
            } catch (Exception e) {
                System.out.print(prompt);
            }
        }
    }

    public double promptDouble(String prompt, double min, double max) {
        System.out.print(prompt);
        while (true) {
            String s = scanner.nextLine();
            try {
                double v = Double.parseDouble(s.trim());
                if (v < min || v > max) {
                    System.out.print(prompt);
                    continue;
                }
                return v;
            } catch (Exception e) {
                System.out.print(prompt);
            }
        }
    }

    public boolean promptYesNo(String prompt) {
        System.out.print(prompt);
        while (true) {
            String s = scanner.nextLine();
            if (s == null) {
                System.out.print(prompt);
                continue;
            }
            s = s.trim().toLowerCase();
            if (s.equals("y") || s.equals("yes")) return true;
            if (s.equals("n") || s.equals("no")) return false;
            System.out.print(prompt);
        }
    }

    public List<String> promptStringList(String prompt, String sep) {
        String s = promptString(prompt);
        String[] arr = s.split(sep);
        List<String> list = new ArrayList<>();
        for (String x : arr) {
            String t = x.trim();
            if (!t.isEmpty()) list.add(t);
        }
        return list;
    }
}


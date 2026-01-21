package com.example.finalbaytjabraproject1111.util;

import java.time.LocalTime;

public class ParseUtil {

    private ParseUtil() {}

    public static int safeInt(String s, int def) {
        try {
            if (s == null) return def;
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static double safeDouble(String s, double def) {
        try {
            if (s == null) return def;
            return Double.parseDouble(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    public static Double parseNonNegativeDoubleOrNull(String s) {
        try {
            if (s == null) return null;
            String t = s.trim();
            if (t.isEmpty()) return null;
            double v = Double.parseDouble(t);
            return v < 0 ? null : v;
        } catch (Exception e) {
            return null;
        }
    }

    public static Integer parsePositiveIntOrNull(String s) {
        try {
            if (s == null) return null;
            String t = s.trim();
            if (t.isEmpty()) return null;
            int v = Integer.parseInt(t);
            return v <= 0 ? null : v;
        } catch (Exception e) {
            return null;
        }
    }

    public static LocalTime parseTimeHHmmOrNull(String s) {
        try {
            if (s == null) return null;
            String t = s.trim();
            if (t.isEmpty()) return null;

            String[] parts = t.split(":");
            if (parts.length != 2) return null;

            int hh = Integer.parseInt(parts[0]);
            int mm = Integer.parseInt(parts[1]);

            if (hh < 0 || hh > 23 || mm < 0 || mm > 59) return null;

            return LocalTime.of(hh, mm);
        } catch (Exception e) {
            return null;
        }
    }
}

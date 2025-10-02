package com.testinium.beymen.utils;

public final class PriceUtils {
    private PriceUtils() {}

    public static double parsePrice(String raw) {
        if (raw == null) return 0d;
        String cleaned = raw.replaceAll("[^0-9,\\.]", "")
                .replace(".", "")
                .replace(",", ".");
        if (cleaned.isEmpty()) return 0d;
        return Double.parseDouble(cleaned);
    }
}

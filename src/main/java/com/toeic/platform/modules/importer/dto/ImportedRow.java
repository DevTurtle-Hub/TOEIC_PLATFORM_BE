package com.toeic.platform.modules.importer.dto;

import java.text.Normalizer;
import java.util.Map;
import java.util.regex.Pattern;

public record ImportedRow(int rowNumber, Map<String, String> values) {
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");

    public String value(String... aliases) {
        String bestValue = null;
        int bestScore = 0;

        for (String alias : aliases) {
            String normalizedAlias = normalizeKey(alias);
            String value = values.get(normalizedAlias);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }

            for (Map.Entry<String, String> entry : values.entrySet()) {
                String candidateValue = entry.getValue();
                if (candidateValue == null || candidateValue.isBlank()) {
                    continue;
                }

                int score = matchScore(entry.getKey(), normalizedAlias);
                if (score > bestScore) {
                    bestScore = score;
                    bestValue = candidateValue.trim();
                }
            }
        }

        return bestValue;
    }

    public static String normalizeKey(String value) {
        if (value == null) {
            return "";
        }

        String normalized = value.trim().toLowerCase()
                .replace('đ', 'd');
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFD);
        normalized = DIACRITICS.matcher(normalized).replaceAll("");
        return normalized.replaceAll("[^a-z0-9]", "");
    }

    private static int matchScore(String normalizedHeader, String normalizedAlias) {
        if (normalizedHeader == null || normalizedAlias == null || normalizedAlias.length() < 2) {
            return 0;
        }
        if (normalizedHeader.equals(normalizedAlias)) {
            return 100 + normalizedAlias.length();
        }
        if (normalizedHeader.startsWith(normalizedAlias) || normalizedHeader.endsWith(normalizedAlias)) {
            return 80 + normalizedAlias.length();
        }
        if (normalizedAlias.length() >= 6 && normalizedHeader.contains(normalizedAlias)) {
            return 60 + normalizedAlias.length();
        }
        if (normalizedHeader.length() >= 3 && normalizedAlias.contains(normalizedHeader)) {
            return 40 + normalizedHeader.length();
        }
        return 0;
    }
}

package com.samyak.covidtracker.utils;

import com.samyak.covidtracker.model.CountryData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parses the compact WHO COVID-19 global table CSV (~12 KB).
 */
public final class WhoCsvParser {

    private WhoCsvParser() {
    }

    public static List<CountryData> parse(String csvContent, String lastModifiedHeader) {
        List<CountryData> result = new ArrayList<>();
        if (csvContent == null || csvContent.trim().isEmpty()) {
            return result;
        }

        String updatedLabel = FormatUtils.formatHttpDate(lastModifiedHeader);
        String[] lines = csvContent.split("\\r?\\n");
        // Skip header row (index 0)
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            List<String> cols = splitCsvLine(line);
            if (cols.size() < 12) {
                continue;
            }
            String name = cols.get(0).trim();
            if (name.isEmpty()) {
                continue;
            }
            String region = cols.get(1).trim();
            if (region.isEmpty()) {
                region = "Global".equalsIgnoreCase(name) ? "Worldwide" : "Other";
            }

            result.add(new CountryData(
                    name,
                    region,
                    FormatUtils.parseLong(cols.get(2)),
                    FormatUtils.parseLong(cols.get(3)),
                    FormatUtils.parseLong(cols.get(4)),
                    FormatUtils.parseLong(cols.get(6)),
                    FormatUtils.parseLong(cols.get(7)),
                    FormatUtils.parseLong(cols.get(8)),
                    FormatUtils.parseLong(cols.get(9)),
                    FormatUtils.parseLong(cols.get(11)),
                    updatedLabel
            ));
        }

        // Keep "Global" pinned at top, then sort descending by cumulative cases
        Collections.sort(result, (a, b) -> {
            boolean aGlobal = "Global".equalsIgnoreCase(a.getCountry());
            boolean bGlobal = "Global".equalsIgnoreCase(b.getCountry());
            if (aGlobal != bGlobal) {
                return aGlobal ? -1 : 1;
            }
            return Long.compare(b.getCases(), a.getCases());
        });

        return result;
    }

    static List<String> splitCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }
}

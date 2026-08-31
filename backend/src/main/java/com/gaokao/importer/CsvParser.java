package com.gaokao.importer;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 简单 CSV 解析器（Demo 用，按逗号分割，不支持字段内逗号/引号转义）。
 */
@Component
public class CsvParser {

    /**
     * 解析 CSV 文本为行集合，第一行为表头。
     */
    public List<Map<String, String>> parse(String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            return List.of();
        }
        String[] lines = csvContent.trim().split("\\r?\\n");
        if (lines.length == 0) {
            return List.of();
        }
        String[] headers = splitLine(lines[0]);
        List<Map<String, String>> rows = new ArrayList<>();
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] values = splitLine(line);
            Map<String, String> row = new HashMap<>();
            for (int j = 0; j < headers.length; j++) {
                row.put(headers[j].trim(), j < values.length ? values[j].trim() : null);
            }
            rows.add(row);
        }
        return rows;
    }

    private String[] splitLine(String line) {
        return line.split(",", -1);
    }
}

package org.patrones.creacionales.builder;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Report {
    private final List<Map<String, Object>> sections = new ArrayList<>();

    public void addSection(Map<String, Object> section) {
        sections.add(section);
    }

    public List<Map<String, Object>> getSections() {
        return sections;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> s : sections) {
            sb.append(s.toString()).append(System.lineSeparator());
        }
        return sb.toString();
    }
}


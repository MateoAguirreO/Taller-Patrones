package org.patrones.creacionales.factory;

import java.util.HashMap;
import java.util.Map;

public class Alineamiento implements IAnalisis {

    @Override
    public Map<String, Object> analizar(Map<String, String> input, int pasos) {
        Map<String, Object> result = new HashMap<>();
        result.put("type", "alineamiento");

        String id1 = input.getOrDefault("id1", "seq1");
        String id2 = input.getOrDefault("id2", "seq2");
        String s1 = input.getOrDefault("sequence1", "").replaceAll("\\s+", "").toUpperCase();
        String s2 = input.getOrDefault("sequence2", "").replaceAll("\\s+", "").toUpperCase();

        int len1 = s1.length();
        int len2 = s2.length();

        result.put("id1", id1);
        result.put("id2", id2);
        result.put("len1", len1);
        result.put("len2", len2);

        if (len1 == 0 || len2 == 0) {
            result.put("similitud", 0.0);
            result.put("masLarga", len1 >= len2 ? id1 : id2);
            result.put("valid", false);
            result.put("errors", "Una o ambas secuencias están vacías");
            return result;
        }

        int min = Math.min(len1, len2);
        int max = Math.max(len1, len2);
        double similitud = ((double) min / (double) max) * 100.0;

        result.put("similitud", similitud);
        result.put("masLarga", len1 > len2 ? id1 : (len2 > len1 ? id2 : "igual"));
        result.put("valid", true);
        System.out.println("Alineamiento entre " + id1 + " y " + id2 + ": similitud=" + String.format("%.2f", similitud) + "%");

        return result;
    }
}

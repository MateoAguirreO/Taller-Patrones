package org.patrones.creacionales.factory;

import java.util.HashMap;
import java.util.Map;

public class PrediccionDeEstructura implements IAnalisis{
    @Override
    public Map<String, Object> analizar(Map<String, String> input, int pasos) {
        Map<String, Object> result = new HashMap<>();
        result.put("type", "prediccion_estructura");

        String id = input.getOrDefault("id", "seq");
        String seq = input.getOrDefault("sequence", "").replaceAll("\\s+", "").toUpperCase();

        result.put("id", id);

        if (seq.isEmpty()) {
            result.put("structure", "unknown");
            result.put("valid", false);
            result.put("errors", "Secuencia vacía");
            return result;
        }

        int a = 0, t = 0, c = 0, g = 0;
        for (char ch : seq.toCharArray()) {
            switch (ch) {
                case 'A': a++; break;
                case 'T': t++; break;
                case 'C': c++; break;
                case 'G': g++; break;
                default: break;
            }
        }

        int total = a + t + c + g;
        double at = total > 0 ? (double)(a + t) / total : 0.0;
        double cg = total > 0 ? (double)(c + g) / total : 0.0;

        String structure;
        if (at > 0.5) structure = "alfa";
        else if (cg > 0.5) structure = "beta";
        else structure = "mixta";

        result.put("structure", structure);
        result.put("counts", Map.of("A", a, "T", t, "C", c, "G", g));
        result.put("valid", true);
        System.out.println("Predicción de estructura para " + id + ": " + structure + " (A:" + a + ", T:" + t + ", C:" + c + ", G:" + g + ")");
        System.out.println("result: " + result);
        return result;
    }
}

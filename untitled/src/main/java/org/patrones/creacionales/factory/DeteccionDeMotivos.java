package org.patrones.creacionales.factory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeteccionDeMotivos implements IAnalisis{
    @Override
    public Map<String, Object> analizar(Map<String, String> input, int pasos) {
        Map<String, Object> result = new HashMap<>();
        result.put("type", "deteccion_motivos");

        String id = input.getOrDefault("id", "seq");
        String seq = input.getOrDefault("sequence", "").replaceAll("\\s+", "").toUpperCase();
        String motif = input.getOrDefault("motif", "ATG").toUpperCase();

        result.put("id", id);
        result.put("motif", motif);

        List<Integer> positions = new ArrayList<>();
        if (seq.isEmpty() || motif.isEmpty()) {
            result.put("positions", positions);
            result.put("valid", false);
            result.put("errors", "Secuencia o motivo vacío");
            return result;
        }

        for (int i = 0; i <= seq.length() - motif.length(); i++) {
            if (seq.substring(i, i + motif.length()).equals(motif)) {
                positions.add(i); // 0-based positions
            }
        }

        result.put("positions", positions);
        result.put("valid", true);
        System.out.println("Detección de motivos en " + id + ": motivo '" + motif + "' encontrado en " + positions.size() + " posiciones.");
        return result;
    }
}

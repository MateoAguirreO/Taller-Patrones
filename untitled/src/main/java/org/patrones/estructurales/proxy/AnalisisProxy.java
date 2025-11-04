package org.patrones.estructurales.proxy;

import org.patrones.creacionales.factory.IAnalisis;
import org.patrones.creacionales.factory.TipoAnalisis;
import org.patrones.creacionales.factory.FabricaAnalisis;
import org.patrones.creacionales.singleton.AnalysisCache;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


public class AnalisisProxy implements IAnalisis {
    private final IAnalisis real;
    private final AnalysisCache cache = AnalysisCache.getInstance();
    private final TipoAnalisis tipo;

    public AnalisisProxy(TipoAnalisis tipo) {
        this.tipo = tipo;
        this.real = new FabricaAnalisis().crearAnalisis(tipo);
        System.out.println("[Proxy] Proxy creado para tipo " + tipo.name() + " (real=" + real.getClass().getSimpleName() + ")");
    }

    @Override
    public Map<String, Object> analizar(Map<String, String> input, int pasos) {
        String key = buildKey(input);
        if (cache.contains(key)) {
            Map<String, Object> cached = cache.get(key);
            Map<String, Object> copy = new HashMap<>(cached);
            copy.put("fromCache", true);
            return copy;
        }

        if (tipo == TipoAnalisis.ALINEAMIENTO) {
            String s1 = input.getOrDefault("sequence1", "");
            String s2 = input.getOrDefault("sequence2", "");
            String id1 = input.getOrDefault("id1", "seq1");
            String id2 = input.getOrDefault("id2", "seq2");

            String s1clean = s1.replaceAll("\\s+", "");
            String s2clean = s2.replaceAll("\\s+", "");
            System.out.println("[Proxy] ALINEAMIENTO check: id1=" + id1 + " len1=" + s1clean.length() + " id2=" + id2 + " len2=" + s2clean.length());

            if (s1clean.isEmpty() && s2clean.isEmpty()) {
                return Map.of("valid", false, "errors", "Ambas secuencias vacías para alineamiento");
            }
            if (s1clean.isEmpty()) {
                return Map.of("valid", false, "errors", "Secuencia 1 vacía (" + id1 + ")");
            }
            if (s2clean.isEmpty()) {
                return Map.of("valid", false, "errors", "Secuencia 2 vacía (" + id2 + ")");
            }

        } else {
            String seq = input.getOrDefault("sequence", "").replaceAll("\\s+", "");
            System.out.println("[Proxy] " + tipo.name() + " check: sequence len=" + seq.length());
            if (seq.isEmpty()) {
                return Map.of("valid", false, "errors", "Secuencia vacía");
            }
        }

        System.out.println("[Proxy] Ejecutando análisis real " + real.getClass().getSimpleName());
        Map<String, Object> result = real.analizar(input, pasos);
        cache.put(key, new HashMap<>(result));
        return result;
    }

    private String buildKey(Map<String, String> input) {
        String kv = input.keySet().stream()
                .sorted()
                .map(k -> k + "=" + input.getOrDefault(k, ""))
                .collect(Collectors.joining("|"));
        return tipo.name() + "|" + kv;
    }
}

package org.patrones.util;

import org.patrones.creacionales.builder.Report;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


public class StructuredReportExporter {

    public static void export(Report report, Path out) throws IOException {
        System.out.println("[Exporter] Exportando reporte a " + out.toAbsolutePath());
        List<Map<String, Object>> sections = report.getSections();
        String nl = System.lineSeparator();
        String delim = ";";
        try (BufferedWriter bw = Files.newBufferedWriter(out, StandardCharsets.UTF_8)) {
            // Cabecera con todas las columnas posibles
            String header = String.join(delim,
                    "type",
                    "id1",
                    "id2",
                    "len1",
                    "len2",
                    "similitud",
                    "masLarga",
                    "id",
                    "motif",
                    "positions",
                    "structure",
                    "countA",
                    "countT",
                    "countC",
                    "countG",
                    "valid",
                    "errors"
            );
            bw.write(header + nl);

            for (Map<String, Object> sec : sections) {
                String type = sec.keySet().iterator().next();
                Object raw = sec.get(type);

                String id1 = "", id2 = "", len1 = "", len2 = "", similitud = "", masLarga = "";
                String id = "", motif = "", positions = "", structure = "";
                String countA = "", countT = "", countC = "", countG = "";
                String valid = "", errors = "";

                if (raw instanceof Map) {
                    Map<?, ?> data = (Map<?, ?>) raw;
                    // Alineamiento
                    if ("alineamiento".equals(type)) {
                        id1 = safeString(data.get("id1"));
                        id2 = safeString(data.get("id2"));
                        len1 = safeString(data.get("len1"));
                        len2 = safeString(data.get("len2"));
                        similitud = safeString(data.get("similitud"));
                        masLarga = safeString(data.get("masLarga"));
                        valid = safeString(data.get("valid"));
                        errors = safeString(data.get("errors"));
                    }
                    // Detección de motivos
                    else if ("deteccion_motivos".equals(type)) {
                        id = safeString(data.get("id"));
                        motif = safeString(data.get("motif"));
                        Object pos = data.get("positions");
                        if (pos instanceof List) {
                            positions = ((List<?>) pos).stream().map(Object::toString).collect(Collectors.joining(";"));
                        } else {
                            positions = safeString(pos);
                        }
                        // Escapar comillas internas, escape() decidirá si encerrar entre comillas
                        if (!positions.isEmpty()) {
                            positions = positions.replace("\"", "\"\"");
                        }
                        valid = safeString(data.get("valid"));
                        errors = safeString(data.get("errors"));
                    }
                    // Predicción de estructura
                    else if ("prediccion_estructura".equals(type)) {
                        id = safeString(data.get("id"));
                        structure = safeString(data.get("structure"));
                        Object counts = data.get("counts");
                        if (counts instanceof Map) {
                            Map<?, ?> c = (Map<?, ?>) counts;
                            countA = safeString(c.get("A"));
                            countT = safeString(c.get("T"));
                            countC = safeString(c.get("C"));
                            countG = safeString(c.get("G"));
                        }
                        valid = safeString(data.get("valid"));
                        errors = safeString(data.get("errors"));
                    }
                } else {
                    // En caso inesperado, vuelca el toString() en errors
                    errors = safeString(raw);
                }

                // Construir línea CSV escapando comillas
                String[] cols = new String[]{type, id1, id2, len1, len2, similitud, masLarga, id, motif, positions, structure, countA, countT, countC, countG, valid, errors};
                String line = toCsvLine(cols, delim);
                bw.write(line + nl);
            }
        }
    }

    private static String safeString(Object o) {
        return o == null ? "" : o.toString();
    }

    private static String toCsvLine(String[] cols, String delim) {
        return java.util.Arrays.stream(cols)
                .map(StructuredReportExporter::escape)
                .collect(Collectors.joining(delim));
    }

    private static String escape(String s) {
        if (s == null) return "";
        String r = s.replace("\"", "\"\"");
        // Añadimos ';' y '\t' como motivos para forzar comillas además de , \n y "
        if (r.contains(",") || r.contains("\n") || r.contains("\"") || r.contains(";") || r.contains("\t")) {
            return "\"" + r + "\"";
        }
        return r;
    }
}

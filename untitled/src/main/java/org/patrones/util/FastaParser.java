package org.patrones.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class FastaParser {

    public static List<Map<String, String>> parse(Path file) throws IOException {
        List<Map<String, String>> sequences = new ArrayList<>();
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        String header = null;
        StringBuilder sb = new StringBuilder();

        for (String raw : lines) {
            String line = raw.trim();
            if (line.isEmpty()) continue;
            if (line.startsWith(">")) {
                // guardar anterior
                if (header != null) {
                    Map<String, String> m = new HashMap<>();
                    m.put("id", header);
                    m.put("sequence", sb.toString());
                    sequences.add(m);
                }
                // nueva cabecera: tomo la primera palabra tras '>' como id
                header = line.substring(1).split("\\s+", 2)[0];
                sb.setLength(0);
            } else {
                sb.append(line);
            }
        }

        // agregar última
        if (header != null) {
            Map<String, String> m = new HashMap<>();
            m.put("id", header);
            m.put("sequence", sb.toString());
            sequences.add(m);
        }

        return sequences;
    }
}

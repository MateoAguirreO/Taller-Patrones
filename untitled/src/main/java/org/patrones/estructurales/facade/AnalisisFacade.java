package org.patrones.estructurales.facade;

import org.patrones.creacionales.factory.TipoAnalisis;
import org.patrones.comportamentales.strategy.StrategyContext;
import org.patrones.creacionales.builder.Report;
import org.patrones.creacionales.builder.ReportBuilder;

import java.util.List;
import java.util.Map;


public class AnalisisFacade {

    public Report generateReport(List<Map<String, String>> sequences, List<TipoAnalisis> analyses, int pasos) {
        System.out.println("[Facade] Iniciando generación de reporte");
        ReportBuilder builder = new ReportBuilder();

        for (TipoAnalisis t : analyses) {
            switch (t) {
                case ALINEAMIENTO:
                    // Alinear primero par (si hay al menos 2)
                    if (sequences.size() >= 2) {
                        Map<String, String> s1 = sequences.get(0);
                        Map<String, String> s2 = sequences.get(1);
                        System.out.println("[Facade] Ejecutando ALINEAMIENTO entre " + s1.get("id") + " y " + s2.get("id"));

                        StrategyContext ctx = new StrategyContext(TipoAnalisis.ALINEAMIENTO);
                        Map<String, Object> res = ctx.execute(Map.of(
                                "id1", s1.get("id"),
                                "id2", s2.get("id"),
                                "sequence1", s1.get("sequence"),
                                "sequence2", s2.get("sequence")
                        ), pasos);

                        builder.addAlineamientoSection(res);
                    }
                    break;
                case DETECCION_DE_MOTIVOS:
                    for (Map<String, String> s : sequences) {
                        System.out.println("[Facade] Ejecutando DETECCION_DE_MOTIVOS para " + s.get("id"));
                        StrategyContext ctx = new StrategyContext(TipoAnalisis.DETECCION_DE_MOTIVOS);
                        Map<String, Object> res = ctx.execute(Map.of(
                                "id", s.get("id"),
                                "sequence", s.get("sequence"),
                                "motif", "ATG"
                        ), pasos);
                        builder.addDeteccionMotivosSection(res);
                    }
                    break;
                case PREDICCION_DE_ESTRUCTURA:
                    for (Map<String, String> s : sequences) {
                        System.out.println("[Facade] Ejecutando PREDICCION_DE_ESTRUCTURA para " + s.get("id"));
                        StrategyContext ctx = new StrategyContext(TipoAnalisis.PREDICCION_DE_ESTRUCTURA);
                        Map<String, Object> res = ctx.execute(Map.of(
                                "id", s.get("id"),
                                "sequence", s.get("sequence")
                        ), pasos);
                        builder.addPrediccionEstructuraSection(res);
                    }
                    break;
            }
        }
        System.out.println("[Facade] Reporte construido");
        return builder.build();
    }
}

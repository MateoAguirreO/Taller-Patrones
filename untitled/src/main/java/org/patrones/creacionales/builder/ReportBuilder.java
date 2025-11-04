package org.patrones.creacionales.builder;

import java.util.Map;


public class ReportBuilder implements IReportBuilder {
    private final Report report = new Report();

    @Override
    public ReportBuilder addAlineamientoSection(Map<String, Object> data) {
        System.out.println("[Builder] Añadiendo sección de Alineamiento");
        report.addSection(Map.of("alineamiento", data));
        return this;
    }

    @Override
    public ReportBuilder addDeteccionMotivosSection(Map<String, Object> data) {
        System.out.println("[Builder] Añadiendo sección de Detección de Motivos");
        report.addSection(Map.of("deteccion_motivos", data));
        return this;
    }

    @Override
    public ReportBuilder addPrediccionEstructuraSection(Map<String, Object> data) {
        System.out.println("[Builder] Añadiendo sección de Predicción de Estructura");
        report.addSection(Map.of("prediccion_estructura", data));
        return this;
    }

    @Override
    public Report build() {
        System.out.println("[Builder] Construyendo reporte final");
        return report;
    }
}

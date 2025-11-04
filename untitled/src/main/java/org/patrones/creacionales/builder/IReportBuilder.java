package org.patrones.creacionales.builder;

public interface IReportBuilder {
    IReportBuilder addAlineamientoSection(java.util.Map<String, Object> data);
    IReportBuilder addDeteccionMotivosSection(java.util.Map<String, Object> data);
    IReportBuilder addPrediccionEstructuraSection(java.util.Map<String, Object> data);
    Report build();
}

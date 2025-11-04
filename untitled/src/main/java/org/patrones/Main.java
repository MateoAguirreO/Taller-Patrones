package org.patrones;

import org.patrones.creacionales.singleton.DBConnection;
import org.patrones.repository.SequenceRepository;
import org.patrones.util.FastaParser;
import org.patrones.util.StructuredReportExporter;
import org.patrones.estructurales.facade.AnalisisFacade;
import org.patrones.creacionales.factory.TipoAnalisis;
import org.patrones.creacionales.builder.Report;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {
    // Rutas fijas a los dos FASTA solicitados (puedes modificarlas si lo necesitas)
    private static final Path FASTA1 = Path.of("src/main/java/org/patrones/docs/sequence.fasta");
    private static final Path FASTA2 = Path.of("src/main/java/org/patrones/docs/sequence2.fasta");

    public static void main(String[] args) {
        System.out.println("Iniciando aplicación de análisis de secuencias (modo menú)...");

        List<Map<String, String>> sequences = new ArrayList<>();
        SequenceRepository repo = new SequenceRepository();
        AnalisisFacade facade = new AnalisisFacade();
        Report lastReport = null;

        try {
            DBConnection db = DBConnection.getInstance();
            Connection conn = db.getConnection();
            if (conn == null || conn.isClosed()) {
                System.err.println("[SINGLETON] No se pudo establecer conexión a la BD. Revise configuración.");
            }
        } catch (Exception e) {
            System.err.println("[SINGLETON] Error inicializando DBConnection: " + e.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Seleccione una opción: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1":
                    // Cargar FASTA fijos
                    System.out.println("Cargando FASTA fijos...");
                    sequences.clear();
                    try {
                        System.out.println("Parseando: " + FASTA1.toAbsolutePath());
                        sequences.addAll(FastaParser.parse(FASTA1));
                    } catch (IOException e) {
                        System.err.println("No se pudo parsear " + FASTA1 + ": " + e.getMessage());
                    }
                    try {
                        System.out.println("Parseando: " + FASTA2.toAbsolutePath());
                        sequences.addAll(FastaParser.parse(FASTA2));
                    } catch (IOException e) {
                        System.err.println("No se pudo parsear " + FASTA2 + ": " + e.getMessage());
                    }
                    System.out.println("Secuencias cargadas: " + sequences.size());
                    break;

                case "2":
                    // Mostrar secuencias cargadas
                    if (sequences.isEmpty()) {
                        System.out.println("No hay secuencias cargadas. Use la opción 1 para cargar los FASTA fijos.");
                    } else {
                        System.out.println("Secuencias en memoria:");
                        for (int i = 0; i < sequences.size(); i++) {
                            Map<String, String> s = sequences.get(i);
                            System.out.println((i + 1) + ") " + s.get("id") + " (len=" + s.get("sequence").length() + ")");
                        }
                    }
                    break;

                case "3":
                    // Guardar secuencias en BD
                    if (sequences.isEmpty()) {
                        System.out.println("No hay secuencias para guardar. Cargue primero los FASTA (opción 1).");
                        break;
                    }
                    try {
                        System.out.println("Guardando secuencias en la base de datos...");
                        for (Map<String, String> s : sequences) {
                            System.out.println("Guardando " + s.get("id") + " (len=" + s.get("sequence").length() + ")...");
                            try {
                                repo.save(s);
                            } catch (SQLException ex) {
                                System.err.println("Error guardando secuencia " + s.get("id") + ": " + ex.getMessage());
                            }
                        }
                        System.out.println("Guardado finalizado.");
                    } catch (Exception e) {
                        System.err.println("Error guardando secuencias: " + e.getMessage());
                    }
                    break;

                case "4":
                    // Ejecutar análisis
                    if (sequences.isEmpty()) {
                        System.out.println("No hay secuencias cargadas. Cargue primero los FASTA (opción 1).");
                        break;
                    }
                    List<TipoAnalisis> chosen = chooseAnalyses(scanner);
                    if (chosen.isEmpty()) {
                        System.out.println("No seleccionó análisis. Volviendo al menú.");
                        break;
                    }
                    System.out.println("[FACADE] Solicitando ejecución de análisis: " + chosen);
                    try {
                        lastReport = facade.generateReport(sequences, chosen, 1);
                        System.out.println("Reporte generado con secciones: " + lastReport.getSections().size());
                    } catch (Exception e) {
                        System.err.println("Error ejecutando análisis: " + e.getMessage());
                        e.printStackTrace(System.err);
                    }
                    break;

                case "5":
                    // Exportar CSV (usa lastReport si existe)
                    if (lastReport == null) {
                        System.out.println("No hay reporte generado. Primero ejecute los análisis (opción 4).");
                        break;
                    }
                    try {
                        Path outDir = Path.of("target");
                        Files.createDirectories(outDir);
                        Path out = outDir.resolve("report.csv");
                        StructuredReportExporter.export(lastReport, out);
                        System.out.println("Reporte exportado a: " + out.toAbsolutePath());
                    } catch (IOException e) {
                        System.err.println("Error exportando reporte: " + e.getMessage());
                    }
                    break;

                case "6":
                    System.out.println("Saliendo. Hasta luego.");
                    running = false;
                    break;

                default:
                    System.out.println("Opción no reconocida. Intente de nuevo.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n=== Menú — Plataforma de análisis de secuencias ===");
        System.out.println("1) Cargar FASTA fijos (sequence.fasta y sequence2.fasta)");
        System.out.println("2) Mostrar secuencias cargadas en memoria");
        System.out.println("3) Guardar secuencias en la base de datos");
        System.out.println("4) Seleccionar y ejecutar análisis");
        System.out.println("5) Exportar último reporte a CSV (target/report.csv)");
        System.out.println("6) Salir");
    }

    private static List<TipoAnalisis> chooseAnalyses(Scanner scanner) {
        System.out.println("Seleccione análisis a ejecutar (separe con comas):");
        System.out.println("1) Alineamiento");
        System.out.println("2) Detección de motivos");
        System.out.println("3) Predicción de estructura");
        System.out.print("Elección (ej: 1,2,3): ");
        String line = scanner.nextLine().trim();
        if (line.isEmpty()) return List.of();
        String[] parts = line.split(",");
        return Arrays.stream(parts)
                .map(String::trim)
                .map(s -> {
                    switch (s) {
                        case "1": return TipoAnalisis.ALINEAMIENTO;
                        case "2": return TipoAnalisis.DETECCION_DE_MOTIVOS;
                        case "3": return TipoAnalisis.PREDICCION_DE_ESTRUCTURA;
                        default: return null;
                    }
                })
                .filter(t -> t != null)
                .collect(Collectors.toList());
    }
}
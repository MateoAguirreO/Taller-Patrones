# Manual de usuario — Plataforma de análisis de secuencias genéticas

## Breve descripción

Aplicación para cargar secuencias en formato FASTA, ejecutar análisis (alineamiento, detección de motivos y predicción de estructura) y exportar un reporte CSV.

## Requisitos previos

- Corretto 21
- Maven para compilar
- Conector JDBC MySQL (por ejemplo: ruta\mysql-connector-java-8.0.25.jar)

## Archivos FASTA incluidos

La aplicación de prueba carga automáticamente dos archivos FASTA fijos ubicados en:

- `src/main/java/org/patrones/docs/sequence.fasta`
- `src/main/java/org/patrones/docs/sequence2.fasta`

## Qué hace `Main`

Al ejecutar `Main` se muestra un menú por consola con las siguientes opciones:

1. Cargar los FASTA fijos (los archivos listados arriba).
2. Mostrar las secuencias cargadas en memoria (identificador y longitud).
3. Guardar las secuencias en la base de datos (tabla `secuenciasfasta`).
4. Seleccionar y ejecutar uno o varios análisis (Alineamiento, Detección de motivos, Predicción de estructura).
5. Exportar el último reporte generado a CSV en `target/report.csv`.
6. Salir.

## Salida y artefactos generados

- Reporte CSV: `target/report.csv` (formato con cabecera; cada fila corresponde a una sección de análisis).
- El informe técnico en Markdown se encuentra en `src/main/java/org/patrones/docs/informe.md`.

## Configuración de la base de datos

La conexión a MySQL se gestiona desde `DBConnection` (Singleton). Por defecto la clase utiliza variables de entorno o valores por defecto que estén implementados en el proyecto. Si necesitas personalizar las credenciales o la URL, configura las variables de entorno o modifica `DBConnection` según tus requerimientos.

## Notas

- La aplicación imprime mensajes cortos en consola para evidenciar el uso de patrones (Factory, Proxy, Strategy, Builder, Facade, Singleton).

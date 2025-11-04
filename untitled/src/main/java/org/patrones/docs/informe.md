# Informe técnico — Plataforma de análisis de secuencias genéticas

Fecha: **2025-11-03**
Autor: **Mateo Aguirre Ocampo**

## Resumen

Este informe detalla la implementación de la **Plataforma de análisis de secuencias genéticas**, cubriendo la aplicación obligatoria de **patrones de diseño** (Factory, Singleton, Builder, Facade, Proxy y Strategy), el **flujo de ejecución** de los análisis (alineamiento, detección de motivos, predicción de estructura), el formato del reporte **CSV** resultante y las indicaciones para su reproducción.

---

## 1. Requisitos del Sistema

Los requisitos funcionales y de diseño clave para la plataforma son:

- **Carga de Secuencias:** Soporte para la carga de secuencias en formato **FASTA**. Almacenamiento persistente en base de datos **MySQL**.
- **Análisis Seleccionables:** El usuario debe poder seleccionar los análisis a ejecutar: **Alineamiento**, **Detección de Motivos** y **Predicción de Estructura**.
- **Generación de Reporte:** El reporte final debe incluir exclusivamente los resultados de los análisis seleccionados.
- **Patrones de Diseño:** Implementación **obligatoria** de los patrones: **Factory**, **Singleton**, **Builder**, **Facade**, **Proxy** y **Strategy**.

---

## 2. Modelo General y Flujo de Ejecución (Diagrama y Pasos)

El diseño del sistema está centrado en el patrón **Facade** (`AnalisisFacade`), que orquesta la interacción entre el almacenamiento (Singleton), la creación de análisis (Factory), la ejecución controlada (Proxy/Strategy) y la construcción del reporte (Builder).

### Flujo de Ejecución (Paso a Paso)

1.  El **usuario** solicita la ejecución de una lista de `TipoAnalisis` y secuencias.
2.  `AnalisisFacade` inicia el proceso y, por cada análisis, crea un **`StrategyContext`** que encapsula a un **`AnalisisProxy`**.
3.  Para cada secuencia (o par de secuencias), se invoca a `StrategyContext.execute(params)`.
4.  `StrategyContext` delega a **`AnalisisProxy.run(params)`**:
    - El **`AnalisisProxy`** construye un `CacheKey` y consulta el **`AnalysisCache`** (**Singleton**).
    - Si hay un resultado en caché, lo devuelve, evitando la ejecución real.
    - Si no, pide la instancia real del análisis (ej. `Alineamiento`) a **`FabricaAnalisis.create(tipo)`** (**Factory**).
    - Ejecuta el análisis real, guarda el resultado en el **`AnalysisCache`** y lo devuelve.
5.  `AnalisisFacade` utiliza el **`ReportBuilder`** (**Builder**) para añadir la sección de resultados.
6.  Al finalizar, `ReportBuilder.build()` construye el `Report` final, y `AnalisisFacade` exporta a CSV.

### Diagrama de Flujo Conceptual del Análisis

![Diagrama de Flujo del Análisis](./Flujo.png)

---

## 3. Implementación Detallada por Patrón (Clases y Responsabilidades)

| Patrón        | Clase(s)                       | Responsabilidad Clave                                                                                                          | Aplicación en el Proyecto                                                                                        |
| :------------ | :----------------------------- | :----------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------- |
| **Factory**   | `FabricaAnalisis`              | Creación de instancias concretas (`IAnalisis`) sin exponer la lógica de instanciación al cliente.                              | Devuelve `Alineamiento`, `DeteccionDeMotivos` o `PrediccionDeEstructura` basado en `TipoAnalisis`.               |
| **Singleton** | `DBConnection` `AnalysisCache` | Asegurar que solo exista una instancia de una clase y proporcionar un punto de acceso global.                                  | `DBConnection` gestiona una única conexión a MySQL. `AnalysisCache` gestiona la caché de resultados de análisis. |
| **Builder**   | `ReportBuilder` `Report`       | Separar la construcción de un objeto complejo (`Report`) de su representación.                                                 | Métodos como `addAlineamientoSection()` para construir el reporte paso a paso.                                   |
| **Facade**    | `AnalisisFacade`               | Proporcionar una interfaz simple y unificada a un subsistema complejo (ejecución de análisis, caché, reporte, persistencia).   | El método `generateReport()` orquesta todos los pasos del proceso.                                               |
| **Proxy**     | `AnalisisProxy`                | Proporcionar un sustituto o intermediario (`Proxy`) para otro objeto (`IAnalisis` real) para control de acceso y validaciones. | Implementa la lógica de **caché** y la **validación** de parámetros antes de ejecutar el análisis real.          |
| **Strategy**  | `StrategyContext`              | Definir una familia de algoritmos (análisis) y hacerlos intercambiables.                                                       | El `StrategyContext.execute()` permite la ejecución de **cualquier** `IAnalisis` a través del `AnalisisProxy`.   |

---

## 4. Reglas de Análisis (Implementación Determinista)

Los análisis se implementan de forma determinista con las siguientes reglas simplificadas:

- **Alineamiento (entre 2 secuencias):**
  - **Similitud:** $\text{Similitud} = (\min(\text{len}1, \text{len}2) / \max(\text{len}1, \text{len}2)) \times 100$.
  - **Mas Larga:** ID de la secuencia con mayor longitud o "igual".
- **Detección de Motivos (por 1 secuencia):**
  - **Motif:** Fijo a **"ATG"** por defecto.
  - **Resultado:** Lista de posiciones (1-based) donde se encuentra el motif.
- **Predicción de Estructura (por 1 secuencia):**
  - **Estructura 'alfa':** Si $(\text{A} + \text{T}) > 50\%$ de la longitud total.
  - **Estructura 'beta':** Si $(\text{C} + \text{G}) > 50\%$ de la longitud total.
  - **Estructura 'mixta':** En cualquier otro caso.

---

## 5. Ejemplo de Reporte CSV

### Formato del Reporte CSV

![Ejemplo de Reporte CSV](./ejemplocsv.png)

## 6. Registros de ejecución

```bash

"C:\Program Files\Amazon Corretto\jdk21.0.9_10\bin\java.exe" "-javaagent:C:\Program Files\JetBrains\IntelliJ IDEA 2025.2.4\lib\idea_rt.jar=49396" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -classpath "C:\Users\USUARIO\Documents\Maestria\Arquitectura\Taller Patrones\untitled\target\classes;C:\Users\USUARIO\.m2\repository\com\mysql\mysql-connector-j\8.1.0\mysql-connector-j-8.1.0.jar;C:\Users\USUARIO\.m2\repository\com\google\protobuf\protobuf-java\3.21.9\protobuf-java-3.21.9.jar" org.patrones.Main
Iniciando aplicación de carga FASTA (modo fijo: 2 archivos)...
Parseando: C:\Users\USUARIO\Documents\Maestria\Arquitectura\Taller Patrones\untitled\src\main\java\org\patrones\docs\sequence4.fasta
Parseando: C:\Users\USUARIO\Documents\Maestria\Arquitectura\Taller Patrones\untitled\src\main\java\org\patrones\docs\sequence2.fasta
Secuencias totales encontradas: 2
Database connection established successfully.
[Singleton] DBConnection instance created
Guardando XM_013159815.2 (len=2429)...
[Repository] Guardando secuencia en BD: XM_013159815.2 (len=2429)
[Singleton] DBConnection instance reused
Guardando HQ287896.1 (len=16569)...
[Repository] Guardando secuencia en BD: HQ287896.1 (len=16569)
[Singleton] DBConnection instance reused
[Facade] Iniciando generación de reporte
[Facade] Ejecutando ALINEAMIENTO entre XM_013159815.2 y HQ287896.1
[Singleton] AnalysisCache instance created
[Factory] Creando instancia de análisis para ALINEAMIENTO => Alineamiento
[Proxy] Proxy creado para tipo ALINEAMIENTO (real=Alineamiento)
[Strategy] Estrategia creada vía Factory/Proxy para tipo: ALINEAMIENTO -> AnalisisProxy
[Proxy] ALINEAMIENTO check: id1=XM_013159815.2 len1=2429 id2=HQ287896.1 len2=16569
[Proxy] Ejecutando análisis real Alineamiento
Alineamiento entre XM_013159815.2 y HQ287896.1: similitud=14,66%
[Builder] Añadiendo sección de Alineamiento
[Facade] Ejecutando DETECCION_DE_MOTIVOS para XM_013159815.2
[Singleton] AnalysisCache instance reused
[Factory] Creando instancia de análisis para DETECCION_DE_MOTIVOS => DeteccionDeMotivos
[Proxy] Proxy creado para tipo DETECCION_DE_MOTIVOS (real=DeteccionDeMotivos)
[Strategy] Estrategia creada vía Factory/Proxy para tipo: DETECCION_DE_MOTIVOS -> AnalisisProxy
[Proxy] DETECCION_DE_MOTIVOS check: sequence len=2429
[Proxy] Ejecutando análisis real DeteccionDeMotivos
Detección de motivos en XM_013159815.2: motivo 'ATG' encontrado en 28 posiciones.
[Builder] Añadiendo sección de Detección de Motivos
[Facade] Ejecutando DETECCION_DE_MOTIVOS para HQ287896.1
[Singleton] AnalysisCache instance reused
[Factory] Creando instancia de análisis para DETECCION_DE_MOTIVOS => DeteccionDeMotivos
[Proxy] Proxy creado para tipo DETECCION_DE_MOTIVOS (real=DeteccionDeMotivos)
[Strategy] Estrategia creada vía Factory/Proxy para tipo: DETECCION_DE_MOTIVOS -> AnalisisProxy
[Proxy] DETECCION_DE_MOTIVOS check: sequence len=16569
[Proxy] Ejecutando análisis real DeteccionDeMotivos
Detección de motivos en HQ287896.1: motivo 'ATG' encontrado en 163 posiciones.
[Builder] Añadiendo sección de Detección de Motivos
[Facade] Ejecutando PREDICCION_DE_ESTRUCTURA para XM_013159815.2
[Singleton] AnalysisCache instance reused
[Factory] Creando instancia de análisis para PREDICCION_DE_ESTRUCTURA => PrediccionDeEstructura
[Proxy] Proxy creado para tipo PREDICCION_DE_ESTRUCTURA (real=PrediccionDeEstructura)
[Strategy] Estrategia creada vía Factory/Proxy para tipo: PREDICCION_DE_ESTRUCTURA -> AnalisisProxy
[Proxy] PREDICCION_DE_ESTRUCTURA check: sequence len=2429
[Proxy] Ejecutando análisis real PrediccionDeEstructura
Predicción de estructura para XM_013159815.2: beta (A:544, T:501, C:690, G:694)
result: {valid=true, counts={T=501, C=690, A=544, G=694}, id=XM_013159815.2, type=prediccion_estructura, structure=beta}
[Builder] Añadiendo sección de Predicción de Estructura
[Facade] Ejecutando PREDICCION_DE_ESTRUCTURA para HQ287896.1
[Singleton] AnalysisCache instance reused
[Factory] Creando instancia de análisis para PREDICCION_DE_ESTRUCTURA => PrediccionDeEstructura
[Proxy] Proxy creado para tipo PREDICCION_DE_ESTRUCTURA (real=PrediccionDeEstructura)
[Strategy] Estrategia creada vía Factory/Proxy para tipo: PREDICCION_DE_ESTRUCTURA -> AnalisisProxy
[Proxy] PREDICCION_DE_ESTRUCTURA check: sequence len=16569
[Proxy] Ejecutando análisis real PrediccionDeEstructura
Predicción de estructura para HQ287896.1: alfa (A:5118, T:4094, C:5182, G:2175)
result: {valid=true, counts={T=4094, C=5182, A=5118, G=2175}, id=HQ287896.1, type=prediccion_estructura, structure=alfa}
[Builder] Añadiendo sección de Predicción de Estructura
[Facade] Reporte construido
[Builder] Construyendo reporte final
Reporte generado con secciones: 5
[Exporter] Exportando reporte a C:\Users\USUARIO\Documents\Maestria\Arquitectura\Taller Patrones\untitled\target\report.csv
Reporte exportado a: C:\Users\USUARIO\Documents\Maestria\Arquitectura\Taller Patrones\untitled\target\report.csv

Process finished with exit code 0
```

## 6. Ejemplo CSV de Salida

El reporte CSV puede encontrarse en la ruta /target/report.csv

package org.patrones.creacionales.factory;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class FabricaAnalisis {
    private final Map<TipoAnalisis, Supplier<IAnalisis>> analisis= new HashMap<>();

    public FabricaAnalisis() {
        analisis.put(TipoAnalisis.ALINEAMIENTO, Alineamiento::new);
        analisis.put(TipoAnalisis.DETECCION_DE_MOTIVOS, DeteccionDeMotivos::new);
        analisis.put(TipoAnalisis.PREDICCION_DE_ESTRUCTURA, PrediccionDeEstructura::new);
    }

    public IAnalisis crearAnalisis(TipoAnalisis tipoAnalisis) {
        IAnalisis instance = analisis.get(tipoAnalisis).get();
        System.out.println("[Factory] Creando instancia de análisis para " + tipoAnalisis.name() + " => " + instance.getClass().getSimpleName());
        return instance;
    }

}

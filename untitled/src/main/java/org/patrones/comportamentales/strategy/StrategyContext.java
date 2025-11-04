package org.patrones.comportamentales.strategy;

import org.patrones.creacionales.factory.IAnalisis;
import org.patrones.creacionales.factory.TipoAnalisis;
import org.patrones.estructurales.proxy.AnalisisProxy;

import java.util.Map;


public class StrategyContext {
    private IAnalisis strategy;

    // Constructor que recibe directamente una estrategia (compatibilidad)
    public StrategyContext(IAnalisis strategy) {
        this.strategy = strategy;
    }

    // Nuevo constructor: crear la estrategia mediante la fábrica (vía Proxy)
    public StrategyContext(TipoAnalisis tipo) {
        // El Proxy internamente usará la FabricaAnalisis para instanciar la estrategia real
        this.strategy = new AnalisisProxy(tipo);
        System.out.println("[Strategy] Estrategia creada vía Factory/Proxy para tipo: " + tipo.name() + " -> " + this.strategy.getClass().getSimpleName());
    }

    public void setStrategy(IAnalisis strategy) {
        this.strategy = strategy;
    }

    // Nuevo setter por tipo
    public void setStrategy(TipoAnalisis tipo) {
        this.strategy = new AnalisisProxy(tipo);
        System.out.println("[Strategy] Estrategia cambiada vía Factory/Proxy a: " + tipo.name());
    }

    public Map<String, Object> execute(Map<String, String> input, int pasos) {
        if (strategy == null) throw new IllegalStateException("Strategy no definida");
        return strategy.analizar(input, pasos);
    }
}

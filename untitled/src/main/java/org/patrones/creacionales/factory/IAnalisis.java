package org.patrones.creacionales.factory;

import java.util.Map;

public interface IAnalisis {
    Map<String, Object> analizar(Map<String, String> input, int pasos);
}
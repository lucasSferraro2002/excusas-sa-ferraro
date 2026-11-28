package com.excusas.strategy;

import com.excusas.chain.Encargado;
import com.excusas.model.Excusa;

public interface EstrategiaDeEvaluacion {
    void manejarExcusa(Encargado encargado, Excusa excusa);

    ModoTrabajo modo();

    /** Por defecto un nuevo día no cambia el modo; ModoVago lo redefine. */
    default void alNuevoDia(Encargado encargado) { }
}

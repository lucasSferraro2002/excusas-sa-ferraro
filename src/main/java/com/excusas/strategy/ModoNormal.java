package com.excusas.strategy;

import com.excusas.chain.Encargado;
import com.excusas.model.Excusa;

public class ModoNormal implements EstrategiaDeEvaluacion {
    @Override
    public void manejarExcusa(Encargado encargado, Excusa excusa) {
        if (!encargado.intentarProcesar(excusa)) {
            encargado.derivar(excusa);
        }
    }

    @Override
    public ModoTrabajo modo() { return ModoTrabajo.NORMAL; }
}

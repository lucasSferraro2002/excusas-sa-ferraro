package com.excusas.strategy;

import com.excusas.chain.Encargado;
import com.excusas.model.Excusa;

public class ModoVago implements EstrategiaDeEvaluacion {
    @Override
    public void manejarExcusa(Encargado encargado, Excusa excusa) {
        encargado.derivar(excusa);
    }

    @Override
    public void alNuevoDia(Encargado encargado) {
        encargado.descansarUnaNoche();
    }

    @Override
    public ModoTrabajo modo() { return ModoTrabajo.VAGO; }
}

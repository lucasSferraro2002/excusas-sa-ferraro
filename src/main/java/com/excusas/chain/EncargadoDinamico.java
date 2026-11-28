package com.excusas.chain;

import com.excusas.model.DatoInvalidoException;
import com.excusas.model.Excusa;
import com.excusas.model.Motivo;
import com.excusas.service.EmailSender;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

public class EncargadoDinamico extends Encargado {
    private final String cargo;
    private final Set<Motivo> motivos;

    public EncargadoDinamico(String nombre, String email, int legajo, EmailSender emailSender,
                             String cargo, Set<Motivo> motivos) {
        super(nombre, email, legajo, emailSender);
        if (cargo == null || cargo.isBlank()) {
            throw new DatoInvalidoException("El cargo es obligatorio");
        }
        if (motivos == null || motivos.isEmpty()) {
            throw new DatoInvalidoException("El encargado debe manejar al menos un motivo");
        }
        this.cargo = cargo.trim();
        this.motivos = EnumSet.copyOf(motivos);
    }

    @Override
    protected boolean puedeProcesar(Excusa excusa) { return motivos.contains(excusa.getMotivo()); }

    @Override
    protected void procesarExcusaEspecifica(Excusa excusa) { excusa.aceptar(this); }

    @Override
    public String getCargo() { return cargo; }

    public Set<Motivo> getMotivos() { return Collections.unmodifiableSet(motivos); }
}

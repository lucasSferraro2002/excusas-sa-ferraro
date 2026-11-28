package com.excusas.api.service;

import com.excusas.api.entity.ExcusaEntity;
import com.excusas.api.repository.ExcusaSpecs;
import com.excusas.model.DatoInvalidoException;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Motivo;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public record FiltroExcusas(Integer legajo, LocalDate desde, LocalDate hasta, Motivo motivo,
                            Integer legajoEncargado, EstadoExcusa estado) {

    public FiltroExcusas {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new DatoInvalidoException("fechaDesde no puede ser posterior a fechaHasta");
        }
    }

    public static FiltroExcusas vacio() {
        return new FiltroExcusas(null, null, null, null, null, null);
    }

    public FiltroExcusas deEmpleado(int legajo) {
        return new FiltroExcusas(legajo, desde, hasta, motivo, legajoEncargado, estado);
    }

    public FiltroExcusas enEstado(EstadoExcusa nuevoEstado) {
        return new FiltroExcusas(legajo, desde, hasta, motivo, legajoEncargado, nuevoEstado);
    }

    public Specification<ExcusaEntity> aSpecification() {
        Specification<ExcusaEntity> spec = ExcusaSpecs.todas();
        if (legajo != null) spec = spec.and(ExcusaSpecs.deEmpleado(legajo));
        if (desde != null) spec = spec.and(ExcusaSpecs.desde(desde));
        if (hasta != null) spec = spec.and(ExcusaSpecs.hasta(hasta));
        if (motivo != null) spec = spec.and(ExcusaSpecs.conMotivo(motivo));
        if (legajoEncargado != null) spec = spec.and(ExcusaSpecs.aceptadaPor(legajoEncargado));
        if (estado != null) spec = spec.and(ExcusaSpecs.enEstado(estado));
        return spec;
    }
}

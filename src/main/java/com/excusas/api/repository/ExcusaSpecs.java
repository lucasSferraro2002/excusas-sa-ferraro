package com.excusas.api.repository;

import com.excusas.api.entity.ExcusaEntity;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Motivo;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ExcusaSpecs {
    private ExcusaSpecs() { }

    public static Specification<ExcusaEntity> todas() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<ExcusaEntity> deEmpleado(int legajo) {
        return (root, query, cb) -> cb.equal(root.get("empleado").get("legajo"), legajo);
    }

    public static Specification<ExcusaEntity> desde(LocalDate fecha) {
        LocalDateTime inicio = fecha.atStartOfDay();
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<LocalDateTime>get("fecha"), inicio);
    }

    public static Specification<ExcusaEntity> hasta(LocalDate fecha) {
        LocalDateTime finExclusivo = fecha.plusDays(1).atStartOfDay();
        return (root, query, cb) -> cb.lessThan(root.<LocalDateTime>get("fecha"), finExclusivo);
    }

    public static Specification<ExcusaEntity> conMotivo(Motivo motivo) {
        return (root, query, cb) -> cb.equal(root.get("motivo"), motivo);
    }

    public static Specification<ExcusaEntity> aceptadaPor(int legajoEncargado) {
        return (root, query, cb) -> cb.equal(root.get("encargadoLegajo"), legajoEncargado);
    }

    public static Specification<ExcusaEntity> enEstado(EstadoExcusa estado) {
        return (root, query, cb) -> cb.equal(root.get("estado"), estado);
    }
}

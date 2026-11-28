package com.excusas.api.mapper;

import com.excusas.api.dto.ExcusaResponse;
import com.excusas.api.dto.ProntuarioResponse;
import com.excusas.api.entity.EmpleadoEntity;
import com.excusas.api.entity.ExcusaEntity;
import com.excusas.api.entity.ProntuarioEntity;
import com.excusas.model.Empleado;
import com.excusas.model.Excusa;
import org.springframework.stereotype.Component;

@Component
public class ExcusaMapper {

    public ExcusaEntity aEntidad(Excusa excusa, EmpleadoEntity empleado) {
        Empleado aceptadaPor = excusa.getAceptadaPor();
        return new ExcusaEntity(
                empleado,
                excusa.getMotivo(),
                excusa.getDescripcion(),
                excusa.getEstado(),
                excusa.getFecha(),
                excusa.getRespuestaFinal(),
                aceptadaPor == null ? null : aceptadaPor.getLegajo(),
                aceptadaPor == null ? null : aceptadaPor.getNombre());
    }

    public ExcusaResponse aResponse(ExcusaEntity entidad) {
        return new ExcusaResponse(
                entidad.getId(),
                entidad.getEmpleado().getLegajo(),
                entidad.getEmpleado().getNombre(),
                entidad.getMotivo(),
                entidad.getDescripcion(),
                entidad.getEstado(),
                entidad.getFecha(),
                entidad.getEncargadoLegajo(),
                entidad.getEncargadoNombre(),
                entidad.getRespuestaFinal());
    }

    public ProntuarioResponse aResponse(ProntuarioEntity entidad) {
        ExcusaEntity excusa = entidad.getExcusa();
        return new ProntuarioResponse(
                entidad.getId(),
                excusa.getEmpleado().getLegajo(),
                excusa.getEmpleado().getNombre(),
                excusa.getId(),
                excusa.getMotivo(),
                excusa.getDescripcion(),
                excusa.getFecha());
    }
}

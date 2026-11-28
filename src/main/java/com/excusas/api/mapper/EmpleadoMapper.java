package com.excusas.api.mapper;

import com.excusas.api.dto.EmpleadoRequest;
import com.excusas.api.dto.EmpleadoResponse;
import com.excusas.api.entity.EmpleadoEntity;
import com.excusas.model.Empleado;
import org.springframework.stereotype.Component;

@Component
public class EmpleadoMapper {

    public EmpleadoEntity aEntidad(EmpleadoRequest request) {
        return new EmpleadoEntity(request.legajo(), request.nombre().trim(), request.email().trim());
    }

    public Empleado aDominio(EmpleadoEntity entidad) {
        return new Empleado(entidad.getNombre(), entidad.getEmail(), entidad.getLegajo());
    }

    public EmpleadoResponse aResponse(EmpleadoEntity entidad) {
        return new EmpleadoResponse(entidad.getLegajo(), entidad.getNombre(), entidad.getEmail());
    }
}

package com.excusas.api.mapper;

import com.excusas.api.dto.EncargadoResponse;
import com.excusas.chain.Encargado;
import com.excusas.model.Motivo;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class EncargadoMapper {

    public EncargadoResponse aResponse(int orden, Encargado encargado) {
        List<Motivo> motivos = Arrays.stream(Motivo.values()).filter(encargado::atiende).toList();
        return new EncargadoResponse(
                orden,
                encargado.getLegajo(),
                encargado.getNombre(),
                encargado.getEmail(),
                encargado.getCargo(),
                encargado.getModo(),
                motivos);
    }
}

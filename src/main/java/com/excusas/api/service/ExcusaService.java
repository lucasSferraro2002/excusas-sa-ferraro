package com.excusas.api.service;

import com.excusas.api.dto.EliminacionResponse;
import com.excusas.api.dto.ExcusaRequest;
import com.excusas.api.dto.ExcusaResponse;
import com.excusas.api.entity.EmpleadoEntity;
import com.excusas.api.entity.ExcusaEntity;
import com.excusas.api.exception.RecursoNoEncontradoException;
import com.excusas.api.mapper.EmpleadoMapper;
import com.excusas.api.mapper.ExcusaMapper;
import com.excusas.api.repository.EmpleadoRepository;
import com.excusas.api.repository.ExcusaRepository;
import com.excusas.api.repository.ProntuarioRepository;
import com.excusas.model.DatoInvalidoException;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Excusa;
import com.excusas.model.Motivo;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExcusaService {
    private static final Sort ORDEN_CRONOLOGICO = Sort.by(Sort.Direction.ASC, "fecha", "id");

    private final EmpleadoRepository empleados;
    private final ExcusaRepository excusas;
    private final ProntuarioRepository prontuarios;
    private final ProntuarioService prontuarioService;
    private final LineaDeEncargados linea;
    private final EmpleadoMapper empleadoMapper;
    private final ExcusaMapper mapper;
    private final Object evaluacion = new Object();

    public ExcusaService(EmpleadoRepository empleados, ExcusaRepository excusas, ProntuarioRepository prontuarios,
                         ProntuarioService prontuarioService, LineaDeEncargados linea,
                         EmpleadoMapper empleadoMapper, ExcusaMapper mapper) {
        this.empleados = empleados;
        this.excusas = excusas;
        this.prontuarios = prontuarios;
        this.prontuarioService = prontuarioService;
        this.linea = linea;
        this.empleadoMapper = empleadoMapper;
        this.mapper = mapper;
    }

    @Transactional
    public ExcusaResponse registrar(ExcusaRequest request) {
        Motivo motivo = Motivo.desde(request.motivo());
        EmpleadoEntity empleado = buscarEmpleado(request.legajo());
        Excusa excusa = motivo.nuevaExcusa(empleadoMapper.aDominio(empleado), request.descripcion());
        ExcusaEntity guardada;
        synchronized (evaluacion) {
            linea.evaluar(excusa);
            guardada = excusas.save(mapper.aEntidad(excusa, empleado));
            prontuarioService.guardarGenerados(guardada);
        }
        return mapper.aResponse(guardada);
    }

    @Transactional(readOnly = true)
    public List<ExcusaResponse> listar(FiltroExcusas filtro) {
        return buscar(filtro);
    }

    @Transactional(readOnly = true)
    public List<ExcusaResponse> listarDeEmpleado(int legajo, FiltroExcusas filtro) {
        buscarEmpleado(legajo);
        return buscar(filtro.deEmpleado(legajo));
    }

    @Transactional(readOnly = true)
    public List<ExcusaResponse> listarRechazadas() {
        return buscar(FiltroExcusas.vacio().enEstado(EstadoExcusa.RECHAZADA));
    }

    @Transactional
    public EliminacionResponse eliminarAnterioresA(LocalDate fechaLimite) {
        if (fechaLimite == null) {
            throw new DatoInvalidoException("Falta el parámetro fechaLimite: no se eliminó ninguna excusa");
        }
        if (fechaLimite.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("fechaLimite no puede ser una fecha futura");
        }
        synchronized (evaluacion) {
            prontuarios.eliminarDeExcusasAnterioresA(fechaLimite.atStartOfDay());
            int eliminadas = excusas.eliminarAnterioresA(fechaLimite.atStartOfDay());
            return new EliminacionResponse(eliminadas, fechaLimite);
        }
    }

    private List<ExcusaResponse> buscar(FiltroExcusas filtro) {
        return excusas.findAll(filtro.aSpecification(), ORDEN_CRONOLOGICO).stream().map(mapper::aResponse).toList();
    }

    private EmpleadoEntity buscarEmpleado(int legajo) {
        return empleados.findById(legajo)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe un empleado con legajo " + legajo));
    }
}

package com.excusas;

import com.excusas.api.entity.EmpleadoEntity;
import com.excusas.api.entity.ExcusaEntity;
import com.excusas.api.repository.EmpleadoRepository;
import com.excusas.api.repository.ExcusaRepository;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Motivo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class ExcusasApiTest {
    @Autowired
    private MockMvc mvc;
    @Autowired
    private EmpleadoRepository empleados;
    @Autowired
    private ExcusaRepository excusas;

    @BeforeEach
    void registrarEmpleado() throws Exception {
        crearEmpleado(10);
    }

    private void crearEmpleado(int legajo) throws Exception {
        mvc.perform(post("/empleados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Juan\",\"email\":\"juan@x.com\",\"legajo\":" + legajo + "}"))
                .andExpect(status().isCreated());
    }

    private String excusa(int legajo, String motivo, String descripcion) {
        return "{\"legajo\":" + legajo + ",\"motivo\":\"" + motivo + "\",\"descripcion\":\"" + descripcion + "\"}";
    }

    @Test
    void registrarEmpleadoRepetidoDevuelveConflicto() throws Exception {
        mvc.perform(post("/empleados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Otro\",\"email\":\"otro@x.com\",\"legajo\":10}"))
                .andExpect(status().isConflict());
    }

    @Test
    void registrarEmpleadoInvalidoDevuelveBadRequest() throws Exception {
        mvc.perform(post("/empleados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"email\":\"no-es-mail\",\"legajo\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles").isNotEmpty());
    }

    @Test
    void listarEmpleadosDevuelveLosRegistrados() throws Exception {
        mvc.perform(get("/empleados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].legajo").value(10));
    }

    @Test
    void unaExcusaTrivialLaAceptaLaRecepcionista() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(10, "QUEDARSE_DORMIDO", "")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACEPTADA"))
                .andExpect(jsonPath("$.legajoEncargado").value(101))
                .andExpect(jsonPath("$.motivo").value("QUEDARSE_DORMIDO"));
    }

    @Test
    void unMotivoInexistenteDevuelveBadRequest() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(10, "VOLAR", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
    }

    @Test
    void unEmpleadoInexistenteDevuelveNotFound() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(999, "QUEDARSE_DORMIDO", "")))
                .andExpect(status().isNotFound());
    }

    @Test
    void unaExcusaInverosimilLaAceptaElCEOYGeneraProntuario() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(10, "INVEROSIMIL", "me abdujeron")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("ACEPTADA"))
                .andExpect(jsonPath("$.legajoEncargado").value(1));

        mvc.perform(get("/prontuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].legajo").value(10))
                .andExpect(jsonPath("$[0].descripcion").value("me abdujeron"));
    }

    @Test
    void cuandoElUltimoEncargadoEstaVagoLaExcusaQuedaRechazada() throws Exception {
        mvc.perform(put("/encargados/modo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"legajo\":1,\"modo\":\"VAGO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modo").value("VAGO"));

        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(10, "INVEROSIMIL", "me abdujeron")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("RECHAZADA"));

        mvc.perform(get("/excusas/rechazadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listarPorEmpleadoYFiltrarPorMotivo() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON).content(excusa(10, "QUEDARSE_DORMIDO", "")));
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON).content(excusa(10, "PERDER_TRANSPORTE", "")));

        mvc.perform(get("/excusas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mvc.perform(get("/excusas").param("motivo", "PERDER_TRANSPORTE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/excusas").param("motivo", "VOLAR"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/excusas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void filtrarPorEncargadoQueLaAcepto() throws Exception {
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON).content(excusa(10, "QUEDARSE_DORMIDO", "")));
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON).content(excusa(10, "INVEROSIMIL", "me abdujeron")));

        mvc.perform(get("/excusas").param("encargado", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].motivo").value("INVEROSIMIL"));
    }

    @Test
    void busquedaExigeLegajoYValidaElRangoDeFechas() throws Exception {
        mvc.perform(get("/excusas/busqueda"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/excusas/busqueda").param("legajo", "10")
                        .param("fechaDesde", "2030-02-01").param("fechaHasta", "2030-01-01"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/excusas/busqueda").param("legajo", "10")
                        .param("fechaDesde", LocalDate.now().toString()).param("fechaHasta", LocalDate.now().toString()))
                .andExpect(status().isOk());
    }

    @Test
    void eliminarExigeFechaLimiteYNoAdmiteFechasFuturas() throws Exception {
        mvc.perform(delete("/excusas/eliminar"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").isNotEmpty());
        mvc.perform(delete("/excusas/eliminar").param("fechaLimite", LocalDate.now().plusDays(1).toString()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void eliminarBorraSoloLasExcusasAnterioresALaFechaLimite() throws Exception {
        EmpleadoEntity empleado = empleados.findById(10).orElseThrow();
        excusas.save(new ExcusaEntity(empleado, Motivo.QUEDARSE_DORMIDO, "", EstadoExcusa.ACEPTADA,
                LocalDateTime.now().minusDays(3), null, 101, "Ana"));
        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON).content(excusa(10, "QUEDARSE_DORMIDO", "")));

        mvc.perform(delete("/excusas/eliminar").param("fechaLimite", LocalDate.now().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.excusasEliminadas").value(1));

        mvc.perform(get("/excusas"))
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void listarEncargadosMuestraOrdenYModo() throws Exception {
        mvc.perform(get("/encargados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0].orden").value(1))
                .andExpect(jsonPath("$[0].cargo").value("Recepcionista"))
                .andExpect(jsonPath("$[0].modo").value("PRODUCTIVO"))
                .andExpect(jsonPath("$[3].cargo").value("CEO"));
    }

    @Test
    void agregarUnEncargadoDinamicoLoUbicaAntesDelCEO() throws Exception {
        mvc.perform(post("/encargados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Marta\",\"email\":\"marta@x.com\",\"legajo\":200,"
                                + "\"cargo\":\"Coach Motivacional\",\"motivos\":[\"INVEROSIMIL\"]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orden").value(4))
                .andExpect(jsonPath("$.cargo").value("Coach Motivacional"));

        mvc.perform(post("/excusas").contentType(MediaType.APPLICATION_JSON)
                        .content(excusa(10, "INVEROSIMIL", "me abdujeron")))
                .andExpect(jsonPath("$.legajoEncargado").value(200));
    }

    @Test
    void agregarEncargadoValidaMotivosYLegajoRepetido() throws Exception {
        mvc.perform(post("/encargados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Marta\",\"email\":\"marta@x.com\",\"legajo\":200,"
                                + "\"cargo\":\"Coach\",\"motivos\":[\"VOLAR\"]}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/encargados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Marta\",\"email\":\"marta@x.com\",\"legajo\":101,"
                                + "\"cargo\":\"Coach\",\"motivos\":[\"INVEROSIMIL\"]}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cambiarModoValidaElModoYElEncargado() throws Exception {
        mvc.perform(put("/encargados/modo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"legajo\":101,\"modo\":\"PEREZOSO\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(put("/encargados/modo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"legajo\":999,\"modo\":\"VAGO\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(put("/encargados/modo").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"legajo\":101,\"modo\":\"normal\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.modo").value("NORMAL"));
    }
}

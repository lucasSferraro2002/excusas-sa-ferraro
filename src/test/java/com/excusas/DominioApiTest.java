package com.excusas;

import com.excusas.chain.Encargado;
import com.excusas.chain.EncargadoDinamico;
import com.excusas.chain.Recepcionista;
import com.excusas.model.DatoInvalidoException;
import com.excusas.model.Empleado;
import com.excusas.model.EstadoExcusa;
import com.excusas.model.Excusa;
import com.excusas.model.Motivo;
import com.excusas.service.EmailSender;
import com.excusas.strategy.ModoTrabajo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DominioApiTest {
    @Mock
    private EmailSender sender;

    private final Empleado empleado = new Empleado("Juan", "juan@x.com", 10);

    @Test
    void motivoDesdeAceptaMinusculasYEspacios() {
        assertEquals(Motivo.QUEDARSE_DORMIDO, Motivo.desde(" quedarse dormido "));
        assertEquals(Motivo.INVEROSIMIL, Motivo.desde("inverosimil"));
    }

    @Test
    void motivoDesdeRechazaValoresInexistentesNulosOVacios() {
        assertThrows(DatoInvalidoException.class, () -> Motivo.desde("VOLAR"));
        assertThrows(DatoInvalidoException.class, () -> Motivo.desde(null));
        assertThrows(DatoInvalidoException.class, () -> Motivo.desde("  "));
    }

    @Test
    void modoDesdeRechazaValoresInexistentes() {
        assertEquals(ModoTrabajo.VAGO, ModoTrabajo.desde("vago"));
        assertThrows(DatoInvalidoException.class, () -> ModoTrabajo.desde("PEREZOSO"));
    }

    @Test
    void laExcusaPasaDePendienteAAceptadaORechazada() {
        Excusa aceptada = Motivo.QUEDARSE_DORMIDO.nuevaExcusa(empleado);
        Excusa rechazada = Motivo.QUEDARSE_DORMIDO.nuevaExcusa(empleado);
        assertEquals(EstadoExcusa.PENDIENTE, aceptada.getEstado());

        aceptada.aceptar(new Recepcionista("Ana", "ana@x.com", 101, sender));
        rechazada.rechazarPorFaltaDePruebas();

        assertEquals(EstadoExcusa.ACEPTADA, aceptada.getEstado());
        assertEquals(101, aceptada.getAceptadaPor().getLegajo());
        assertEquals(EstadoExcusa.RECHAZADA, rechazada.getEstado());
    }

    @Test
    void cambiarModoDejaAlEncargadoEnElModoPedido() {
        Encargado encargado = new Recepcionista("Ana", "ana@x.com", 101, sender);
        assertEquals(ModoTrabajo.PRODUCTIVO, encargado.getModo());

        encargado.cambiarModo(ModoTrabajo.VAGO);
        assertEquals(ModoTrabajo.VAGO, encargado.getModo());

        encargado.cambiarModo(ModoTrabajo.NORMAL);
        assertEquals(ModoTrabajo.NORMAL, encargado.getModo());

        encargado.cambiarModo(ModoTrabajo.PRODUCTIVO);
        assertEquals(ModoTrabajo.PRODUCTIVO, encargado.getModo());
    }

    @Test
    void elModoForzadoSeMantieneAlProcesarUnaExcusa() {
        Encargado encargado = new Recepcionista("Ana", "ana@x.com", 101, sender);
        encargado.cambiarModo(ModoTrabajo.NORMAL);

        encargado.revisarExcusa(Motivo.QUEDARSE_DORMIDO.nuevaExcusa(empleado));

        assertEquals(ModoTrabajo.NORMAL, encargado.getModo());
    }

    @Test
    void elEncargadoDinamicoAceptaSoloSusMotivosYSeRegistraComoQuienAcepto() {
        Set<Motivo> motivos = EnumSet.of(Motivo.INVEROSIMIL);
        Encargado coach = new EncargadoDinamico("Marta", "marta@x.com", 200, sender, "Coach Motivacional", motivos);
        Excusa propia = Motivo.INVEROSIMIL.nuevaExcusa(empleado, "me abdujeron");
        Excusa ajena = Motivo.QUEDARSE_DORMIDO.nuevaExcusa(empleado);

        coach.revisarExcusa(propia);
        coach.revisarExcusa(ajena);

        assertEquals(EstadoExcusa.ACEPTADA, propia.getEstado());
        assertEquals(200, propia.getAceptadaPor().getLegajo());
        assertEquals(EstadoExcusa.RECHAZADA, ajena.getEstado());
        assertEquals("Coach Motivacional", coach.getCargo());
    }

    @Test
    void elEncargadoDinamicoExigeCargoYMotivos() {
        assertThrows(DatoInvalidoException.class,
                () -> new EncargadoDinamico("Marta", "m@x.com", 200, sender, "Coach", EnumSet.noneOf(Motivo.class)));
        assertThrows(DatoInvalidoException.class,
                () -> new EncargadoDinamico("Marta", "m@x.com", 200, sender, " ", EnumSet.of(Motivo.INVEROSIMIL)));
    }

    @Test
    void atiendeRespetaLaJerarquiaDeNiveles() {
        Encargado recepcionista = new Recepcionista("Ana", "ana@x.com", 101, sender);

        assertTrue(recepcionista.atiende(Motivo.QUEDARSE_DORMIDO));
        assertFalse(recepcionista.atiende(Motivo.INVEROSIMIL));
    }
}

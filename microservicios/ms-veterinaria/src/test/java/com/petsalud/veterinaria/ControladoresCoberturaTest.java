package com.petsalud.veterinaria;

import com.petsalud.veterinaria.controller.*;
import com.petsalud.veterinaria.entity.*;
import com.petsalud.veterinaria.repository.*;
import com.petsalud.veterinaria.service.*;
import com.petsalud.veterinaria.security.Acceso;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControladoresCoberturaTest {

    @Mock private Acceso acceso;
    @Mock private ExpedienteMedicoService expedienteMedicoService;
    @Mock private CitaService citaService;
    @Mock private ExpedienteMedicoRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;
    @InjectMocks private ExpedienteMedicoController expedienteController;
    @InjectMocks private CitaController citaController;
    @BeforeEach
    void configurarPeticion() {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request));
    }

    @AfterEach
    void limpiarPeticion() {
        RequestContextHolder.resetRequestAttributes();
    }

    private ExpedienteMedico expediente() {
        ExpedienteMedico e = new ExpedienteMedico();
        e.setId(1L);
        return e;
    }
    private Cita cita() {
        Cita c = new Cita();
        c.setId(1L);
        return c;
    }
    @Test
    void agregarExpediente201() {
        ExpedienteMedico e = expediente();

        when(expedienteMedicoService.agregarRegistro(1L, 2L, e))
                .thenReturn(e);

        var respuesta =
                expedienteController.agregarRegistro(1L, 2L, e);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("eliminar"));

        verify(acceso).veterinarioId(2L);
    }

    @Test
    void obtenerExpediente200() {
        ExpedienteMedico e = expediente();

        when(expedienteMedicoService.obtenerRegistroPorId(1L))
                .thenReturn(Optional.of(e));

        when(acceso.expediente(e)).thenReturn(true);

        assertEquals(HttpStatus.OK,
                expedienteController.obtenerRegistroPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerExpediente404() {
        when(expedienteMedicoService.obtenerRegistroPorId(999L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                expedienteController.obtenerRegistroPorId(999L)
                        .getStatusCode());
    }

    @Test
    void listarExpedientesPorMascota200() {
        ExpedienteMedico permitido = expediente();
        ExpedienteMedico rechazado = expediente();

        rechazado.setId(2L);

        when(expedienteMedicoService.listarRegistrosPorMascota(1L))
                .thenReturn(List.of(permitido, rechazado));

        when(acceso.expediente(permitido)).thenReturn(true);
        when(acceso.expediente(rechazado)).thenReturn(false);

        var respuesta =
                expedienteController.listarRegistrosPorMascota(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertSame(permitido,
                respuesta.getBody().getContent()
                        .iterator().next().getContent());
    }

    @Test
    void listarTodosExpedientes200() {
        ExpedienteMedico e = expediente();

        when(expedienteRepository.findAll())
                .thenReturn(List.of(e));

        when(acceso.expediente(e)).thenReturn(true);

        var respuesta =
                expedienteController.listarExpedientes();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void eliminarExpediente204() {
        assertEquals(HttpStatus.NO_CONTENT,
                expedienteController.eliminarRegistro(1L)
                        .getStatusCode());

        verify(expedienteMedicoService).eliminarRegistro(1L);
    }

    @Test
    void agendarCita201() {
        Cita c = cita();

        LocalDateTime fecha =
                LocalDateTime.now().plusDays(2);

        var solicitud = new CitaController.SolicitudCita(
                1L, 2L, fecha, "Control veterinario");

        when(citaService.agendarCita(
                1L, 2L, fecha, "Control veterinario"))
                .thenReturn(c);

        var respuesta =
                citaController.agendarCita(solicitud);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("cancelar"));
        assertTrue(respuesta.getBody().hasLink("actualizar-estado"));

        verify(acceso).mascotaId(1L);
    }

    @Test
    void obtenerCita200() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        assertEquals(HttpStatus.OK,
                citaController.obtenerCitaPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerCita404() {
        when(citaService.obtenerCitaPorId(999L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                citaController.obtenerCitaPorId(999L)
                        .getStatusCode());
    }

    @Test
    void actualizarEstadoCita200() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        when(citaService.actualizarEstadoCita(1L, "CONFIRMADA"))
                .thenReturn(c);

        assertEquals(HttpStatus.OK,
                citaController.actualizarEstadoCita(
                        1L, "CONFIRMADA").getStatusCode());

        verify(acceso).exigir(true);

        verify(citaService)
                .actualizarEstadoCita(1L, "CONFIRMADA");
    }

    @Test
    void cancelarCita204() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT,
                citaController.cancelarCita(1L)
                        .getStatusCode());

        verify(citaService).cancelarCita(1L);
    }

    @Test
    void cancelarCitaInexistente404() {
        when(citaService.obtenerCitaPorId(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> citaController.cancelarCita(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(citaService, never()).cancelarCita(anyLong());
    }

    @Test
    void listarCitasPorMascota200() {
        Cita c = cita();

        when(citaService.listarCitasPorMascota(1L))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasPorMascota(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarCitasPorVeterinario200() {
        Cita c = cita();

        when(citaService.listarCitasPorVeterinario(2L))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasPorVeterinario(2L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarCitasEntreFechas200() {
        Cita c = cita();

        String inicio = "2027-01-01T00:00:00";
        String fin = "2027-01-31T23:59:59";

        when(citaService.listarCitasEntreFechas(
                LocalDateTime.parse(inicio),
                LocalDateTime.parse(fin)))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasEntreFechas(inicio, fin);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarTodasCitas200() {
        Cita permitida = cita();
        Cita rechazada = cita();

        rechazada.setId(2L);

        when(citaRepository.findAll())
                .thenReturn(List.of(permitida, rechazada));

        when(acceso.cita(permitida)).thenReturn(true);
        when(acceso.cita(rechazada)).thenReturn(false);

        var respuesta = citaController.listarCitas();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertSame(permitida,
                respuesta.getBody().getContent()
                        .iterator().next().getContent());
    }

    @Test
    void rechazarAccesoCita403() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(false);

        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(acceso).exigir(false);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> citaController.cancelarCita(1L));

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());

        verify(citaService, never()).cancelarCita(anyLong());
    }
}

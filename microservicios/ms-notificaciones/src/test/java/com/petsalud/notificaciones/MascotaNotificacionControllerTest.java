package com.petsalud.notificaciones;

import com.petsalud.notificaciones.controller.*;
import com.petsalud.notificaciones.entity.*;
import com.petsalud.notificaciones.repository.*;
import com.petsalud.notificaciones.service.*;
import com.petsalud.notificaciones.security.Acceso;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class MascotaNotificacionControllerTest {

    @Mock
    private NotificacionService notificacionService;
    @Mock
    private NotificacionRepository notificacionRepository;
    @Mock
    private Acceso acceso;
    @InjectMocks
    private NotificacionController notificacionController;
    private MockMvc mockMvc;
    @BeforeEach void configurar() { mockMvc = MockMvcBuilders.standaloneSetup(notificacionController).build(); }
    private Notificacion notificacion() {
        Notificacion notificacion = new Notificacion();
        notificacion.setId(1L);
        notificacion.setMensaje("Recordatorio de cita");
        notificacion.setUsuarioId(1L);
        return notificacion;
    }
    private void prepararNotificacion() {
        when(notificacionRepository.findById(1L))
                .thenReturn(Optional.of(notificacion()));

        when(acceso.usuario(1L))
                .thenReturn(true);
    }
    @Test
    void enviarNotificacionCorrectamente() throws Exception {

        when(notificacionService.enviarNotificacion(
                eq(1L), any(Notificacion.class)))
                .thenReturn(notificacion());

        mockMvc.perform(post("/api/notificaciones/usuario/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "mensaje": "Recordatorio de cita",
                        "tipo": "CITA",
                        "leida": false
                    }
                    """))
                .andExpect(status().isCreated());

        verify(notificacionService)
                .enviarNotificacion(eq(1L), any(Notificacion.class));
    }

    @Test
    void consultarNotificacionCorrectamente() throws Exception {

        prepararNotificacion();

        when(notificacionService.obtenerNotificacionPorId(1L))
                .thenReturn(Optional.of(notificacion()));

        mockMvc.perform(get("/api/notificaciones/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje")
                        .value("Recordatorio de cita"));
    }

    @Test
    void consultarNotificacionInexistente() throws Exception {

        when(notificacionRepository.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/notificaciones/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void notificacionNoEncontradaEnServicio() throws Exception {

        prepararNotificacion();

        when(notificacionService.obtenerNotificacionPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/notificaciones/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void listarNotificacionesPorUsuario() throws Exception {

        when(notificacionService.listarNotificacionesPorUsuario(1L))
                .thenReturn(List.of(notificacion()));

        mockMvc.perform(get("/api/notificaciones/usuario/1"))
                .andExpect(status().isOk());

        verify(notificacionService)
                .listarNotificacionesPorUsuario(1L);
    }

    @Test
    void listarNotificacionesNoLeidas() throws Exception {

        when(notificacionService.listarNotificacionesNoLeidas(1L))
                .thenReturn(List.of(notificacion()));

        mockMvc.perform(
                get("/api/notificaciones/usuario/1/no-leidas"))
                .andExpect(status().isOk());

        verify(notificacionService)
                .listarNotificacionesNoLeidas(1L);
    }

    @Test
    void listarNotificacionesVacias() throws Exception {

        when(notificacionService.listarNotificacionesPorUsuario(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/notificaciones/usuario/1"))
                .andExpect(status().isOk());
    }

    @Test
    void listarNotificacionesNoLeidasVacias() throws Exception {

        when(notificacionService.listarNotificacionesNoLeidas(1L))
                .thenReturn(List.of());

        mockMvc.perform(
                get("/api/notificaciones/usuario/1/no-leidas"))
                .andExpect(status().isOk());
    }

    @Test
    void marcarNotificacionComoLeida() throws Exception {

        prepararNotificacion();

        mockMvc.perform(put("/api/notificaciones/1/leida"))
                .andExpect(status().isNoContent());

        verify(notificacionService).marcarComoLeida(1L);
    }

    @Test
    void eliminarNotificacionCorrectamente() throws Exception {

        prepararNotificacion();

        mockMvc.perform(delete("/api/notificaciones/1"))
                .andExpect(status().isNoContent());

        verify(notificacionService).eliminarNotificacion(1L);
    }

    @Test
    void eliminarNotificacionInexistente() throws Exception {

        when(notificacionRepository.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/notificaciones/999"))
                .andExpect(status().isNotFound());

        verify(notificacionService, never())
                .eliminarNotificacion(anyLong());
    }
}

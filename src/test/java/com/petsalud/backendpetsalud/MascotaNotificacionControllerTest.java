package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.service.*;
import com.petsalud.backendpetsalud.security.Acceso;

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
    private MascotaService mascotaService;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private NotificacionService notificacionService;

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private Acceso acceso;

    @InjectMocks
    private MascotaController mascotaController;

    @InjectMocks
    private NotificacionController notificacionController;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        mascotaController,
                        notificacionController)
                .build();
    }

    private Mascota mascota() {
        Mascota mascota = new Mascota();
        mascota.setId(1L);
        mascota.setNombre("Ares");
        mascota.setEspecie("Perro");
        mascota.setRaza("Akita");
        return mascota;
    }

    private Notificacion notificacion() {
        Notificacion notificacion = new Notificacion();
        notificacion.setId(1L);
        notificacion.setMensaje("Recordatorio de cita");
        notificacion.setUsuario(new Usuario());
        return notificacion;
    }

    private void prepararMascota() {
        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota()));

        when(acceso.mascota(any(Mascota.class)))
                .thenReturn(true);
    }

    private void prepararNotificacion() {
        when(notificacionRepository.findById(1L))
                .thenReturn(Optional.of(notificacion()));

        when(acceso.usuario(any(Usuario.class)))
                .thenReturn(true);
    }

    // PRUEBAS DE MASCOTAS

    @Test
    void registrarMascotaCorrectamente() throws Exception {

        when(mascotaService.registrarMascota(
                any(Mascota.class), eq(1L)))
                .thenReturn(mascota());

        mockMvc.perform(post("/api/mascotas/propietario/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "Ares",
                        "especie": "Perro",
                        "raza": "Akita"
                    }
                    """))
                .andExpect(status().isCreated());

        verify(mascotaService)
                .registrarMascota(any(Mascota.class), eq(1L));
    }

    @Test
    void consultarMascotaCorrectamente() throws Exception {

        prepararMascota();

        when(mascotaService.obtenerMascotaPorId(1L))
                .thenReturn(Optional.of(mascota()));

        mockMvc.perform(get("/api/mascotas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ares"));
    }

    @Test
    void consultarMascotaInexistente() throws Exception {

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/mascotas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void mascotaNoEncontradaEnServicio() throws Exception {

        prepararMascota();

        when(mascotaService.obtenerMascotaPorId(1L))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/mascotas/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarMascotaCorrectamente() throws Exception {

        prepararMascota();

        when(mascotaService.actualizarMascota(
                eq(1L), any(Mascota.class)))
                .thenReturn(mascota());

        mockMvc.perform(put("/api/mascotas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "nombre": "Ares",
                        "especie": "Perro",
                        "raza": "Akita"
                    }
                    """))
                .andExpect(status().isOk());

        verify(mascotaService)
                .actualizarMascota(eq(1L), any(Mascota.class));
    }

    @Test
    void eliminarMascotaCorrectamente() throws Exception {

        prepararMascota();

        mockMvc.perform(delete("/api/mascotas/1"))
                .andExpect(status().isNoContent());

        verify(mascotaService).eliminarMascota(1L);
    }

    @Test
    void listarMascotasPorPropietario() throws Exception {

        when(mascotaService.listarMascotasPorPropietario(1L))
                .thenReturn(List.of(mascota()));

        mockMvc.perform(get("/api/mascotas/propietario/1"))
                .andExpect(status().isOk());

        verify(mascotaService)
                .listarMascotasPorPropietario(1L);
    }

    @Test
    void listarMascotasVacias() throws Exception {

        when(mascotaService.listarMascotasPorPropietario(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/mascotas/propietario/1"))
                .andExpect(status().isOk());
    }

    @Test
    void eliminarMascotaInexistente() throws Exception {

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(delete("/api/mascotas/999"))
                .andExpect(status().isNotFound());

        verify(mascotaService, never())
                .eliminarMascota(anyLong());
    }

    // PRUEBAS DE NOTIFICACIONES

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
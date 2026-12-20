package com.petsalud.veterinaria;

import com.petsalud.veterinaria.controller.*;
import com.petsalud.veterinaria.entity.*;
import com.petsalud.veterinaria.repository.*;
import com.petsalud.veterinaria.service.*;
import com.petsalud.veterinaria.security.Acceso;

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
    private Acceso acceso;
    @InjectMocks
    private MascotaController mascotaController;
    private MockMvc mockMvc;
    @BeforeEach void configurar() { mockMvc = MockMvcBuilders.standaloneSetup(mascotaController).build(); }
    private Mascota mascota() {
        Mascota mascota = new Mascota();
        mascota.setId(1L);
        mascota.setNombre("Ares");
        mascota.setEspecie("Perro");
        mascota.setRaza("Akita");
        return mascota;
    }
    private void prepararMascota() {
        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota()));

        when(acceso.mascota(any(Mascota.class)))
                .thenReturn(true);
    }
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

}

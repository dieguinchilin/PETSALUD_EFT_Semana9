package com.petsalud.veterinaria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // PRUEBAS ORIGINALES

    @Test
    void accesoSinAutenticacion() throws Exception {
        mockMvc.perform(get("/api/mascotas/1"))
                .andExpect(status().isUnauthorized());
    }









    @Test
    void citaInexistente() throws Exception {
        mockMvc.perform(get("/api/citas/999999").with(jwt().authorities(new SimpleGrantedAuthority("VETERINARIO"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void expedienteInexistente() throws Exception {
        mockMvc.perform(get("/api/expedientes/999999").with(jwt().authorities(new SimpleGrantedAuthority("VETERINARIO"))))
                .andExpect(status().isNotFound());
    }



    @Test
    void verificarDocumentacionOpenAPI() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths").exists());
    }

    @Test
    void verificarSwagger() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
    }

    // NUEVAS PRUEBAS DE INTEGRACION

    @Test
    void listarTodasLasCitas() throws Exception {
        mockMvc.perform(get("/api/citas").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void listarCitasPorMascota() throws Exception {
        mockMvc.perform(get("/api/citas/mascota/999999").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void listarCitasPorVeterinario() throws Exception {
        mockMvc.perform(get("/api/citas/veterinario/999999").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void listarCitasEntreFechas() throws Exception {
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .param("inicio", "2026-01-01T00:00:00")
                        .param("fin", "2030-12-31T23:59:59").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    void rechazarConsultaSinFechas() throws Exception {
        mockMvc.perform(get("/api/citas/entre-fechas").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarCitaInexistente() throws Exception {
        mockMvc.perform(put("/api/citas/999999/estado")
                        .with(csrf())
                        .param("estado", "Confirmada").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelarCitaInexistente() throws Exception {
        mockMvc.perform(delete("/api/citas/999999")
                        .with(csrf()).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void actualizarCitaSinEstado() throws Exception {
        mockMvc.perform(put("/api/citas/1/estado")
                        .with(csrf()).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarCitaConJsonVacio() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarCitaConFechaPasada() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "mascotaId": 1,
                                    "veterinarioId": 1,
                                    "fechaHora": "2020-01-01T10:00:00",
                                    "motivo": "Control general"
                                }
                                """).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarCitaSinMotivo() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "mascotaId": 1,
                                    "veterinarioId": 1,
                                    "fechaHora": "2099-01-01T10:00:00",
                                    "motivo": ""
                                }
                                """).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarCitaSinVeterinario() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "mascotaId": 1,
                                    "fechaHora": "2099-01-01T10:00:00",
                                    "motivo": "Control general"
                                }
                                """).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarCitaSinMascota() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "veterinarioId": 1,
                                    "fechaHora": "2099-01-01T10:00:00",
                                    "motivo": "Control general"
                                }
                                """).with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rechazarJsonIncorrecto() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{").with(jwt().authorities(new SimpleGrantedAuthority("ADMIN"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarCitasSinAutenticacion() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized());
    }


}

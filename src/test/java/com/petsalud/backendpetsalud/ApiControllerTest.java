package com.petsalud.backendpetsalud;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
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
    @WithMockUser(authorities = "ADMIN")
    void listarProductos() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void productoInexistente() throws Exception {
        mockMvc.perform(get("/api/productos/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarVentas() throws Exception {
        mockMvc.perform(get("/api/ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void ventaInexistente() throws Exception {
        mockMvc.perform(get("/api/ventas/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "VETERINARIO")
    void citaInexistente() throws Exception {
        mockMvc.perform(get("/api/citas/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "VETERINARIO")
    void expedienteInexistente() throws Exception {
        mockMvc.perform(get("/api/expedientes/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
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
    @WithMockUser(authorities = "ADMIN")
    void listarTodasLasCitas() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarCitasPorMascota() throws Exception {
        mockMvc.perform(get("/api/citas/mascota/999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarCitasPorVeterinario() throws Exception {
        mockMvc.perform(get("/api/citas/veterinario/999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void listarCitasEntreFechas() throws Exception {
        mockMvc.perform(get("/api/citas/entre-fechas")
                        .param("inicio", "2026-01-01T00:00:00")
                        .param("fin", "2030-12-31T23:59:59"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._links.self.href").exists());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void rechazarConsultaSinFechas() throws Exception {
        mockMvc.perform(get("/api/citas/entre-fechas"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void actualizarCitaInexistente() throws Exception {
        mockMvc.perform(put("/api/citas/999999/estado")
                        .with(csrf())
                        .param("estado", "Confirmada"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void cancelarCitaInexistente() throws Exception {
        mockMvc.perform(delete("/api/citas/999999")
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void actualizarCitaSinEstado() throws Exception {
        mockMvc.perform(put("/api/citas/1/estado")
                        .with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void rechazarCitaConJsonVacio() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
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
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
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
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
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
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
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
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void rechazarJsonIncorrecto() throws Exception {
        mockMvc.perform(post("/api/citas")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listarCitasSinAutenticacion() throws Exception {
        mockMvc.perform(get("/api/citas"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listarUsuariosSinAutenticacion() throws Exception {
        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isUnauthorized());
    }
}
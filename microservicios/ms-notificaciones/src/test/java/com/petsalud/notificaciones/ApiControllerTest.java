package com.petsalud.notificaciones;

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
    void notificacionesSinToken() throws Exception {
        mockMvc.perform(get("/api/notificaciones/usuario/1"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void notificacionInexistente() throws Exception {
        mockMvc.perform(get("/api/notificaciones/999999")
            .with(jwt().authorities(
                new SimpleGrantedAuthority("ADMIN"))))
            .andExpect(status().isNotFound());
    }

    @Test
    void listarNotificacionesAdministrador() throws Exception {
        mockMvc.perform(get("/api/notificaciones/usuario/999999")
            .with(jwt().authorities(
                new SimpleGrantedAuthority("ADMIN"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$._links.self.href").exists());
    }
}

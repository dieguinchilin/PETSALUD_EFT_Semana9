package com.petsalud.usuarios;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.*;

class MicroservicioTest {

    @Test
    void passwordCifrada() {
        var encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("Prueba2026!");
        assertNotEquals("Prueba2026!", hash);
        assertTrue(encoder.matches("Prueba2026!", hash));
    }

    @Test
    void passwordIncorrecta() {
        var encoder = new BCryptPasswordEncoder();
        assertFalse(encoder.matches("incorrecta",
            encoder.encode("Prueba2026!")));
    }
}

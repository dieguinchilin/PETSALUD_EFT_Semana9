package com.petsalud.veterinaria;

import com.petsalud.veterinaria.service.CitaServiceImpl;
import com.petsalud.veterinaria.repository.CitaRepository;
import com.petsalud.veterinaria.entity.Cita;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MicroservicioTest {

    @Test
    void rechazarFechaPasada() {
        var servicio = new CitaServiceImpl();
        assertThrows(ResponseStatusException.class,
            () -> servicio.agendarCita(1L, 2L,
                LocalDateTime.now().minusDays(1), "Control"));
    }

    @Test
    void rechazarMotivoVacio() {
        var servicio = new CitaServiceImpl();
        assertThrows(ResponseStatusException.class,
            () -> servicio.agendarCita(1L, 2L,
                LocalDateTime.now().plusDays(1), ""));
    }

    @Test
    void cancelarCita() {
        var repo = mock(CitaRepository.class);
        var servicio = new CitaServiceImpl();
        ReflectionTestUtils.setField(servicio,
            "citaRepository", repo);

        var cita = new Cita();
        cita.setEstado("Agendada");

        when(repo.findById(1L)).thenReturn(Optional.of(cita));
        when(repo.save(cita)).thenReturn(cita);

        servicio.cancelarCita(1L);

        assertEquals("Cancelada", cita.getEstado());
        verify(repo).save(cita);
    }
}

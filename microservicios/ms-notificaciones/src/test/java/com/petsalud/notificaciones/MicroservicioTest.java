package com.petsalud.notificaciones;

import com.petsalud.notificaciones.entity.Notificacion;
import com.petsalud.notificaciones.repository.NotificacionRepository;
import com.petsalud.notificaciones.service.NotificacionServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MicroservicioTest {

    @Test
    void marcarNotificacionLeida() {
        var repo = mock(NotificacionRepository.class);
        var servicio = new NotificacionServiceImpl();
        ReflectionTestUtils.setField(servicio,
            "notificacionRepository", repo);

        var notificacion = new Notificacion();
        notificacion.setLeida(false);

        when(repo.findById(1L))
            .thenReturn(Optional.of(notificacion));

        servicio.marcarComoLeida(1L);

        assertTrue(notificacion.getLeida());
        verify(repo).save(notificacion);
    }

    @Test
    void eliminarNotificacion() {
        var repo = mock(NotificacionRepository.class);
        var servicio = new NotificacionServiceImpl();
        ReflectionTestUtils.setField(servicio,
            "notificacionRepository", repo);

        servicio.eliminarNotificacion(1L);

        verify(repo).deleteById(1L);
    }
}

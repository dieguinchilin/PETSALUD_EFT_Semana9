
package com.petsalud.notificaciones;

import com.petsalud.notificaciones.entity.Notificacion;
import com.petsalud.notificaciones.entity.Usuario;

import com.petsalud.notificaciones.repository.NotificacionRepository;
import com.petsalud.notificaciones.repository.UsuarioRepository;

import com.petsalud.notificaciones.service.NotificacionServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MascotaNotificacionServiceTest {

    

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    // DATOS DE PRUEBA

    

    private Usuario crearUsuario() {

        Usuario usuario = new Usuario();
        usuario.setId(1L);

        return usuario;
    }

    private Notificacion crearNotificacion() {

        Notificacion notificacion = new Notificacion();

        notificacion.setId(1L);
        notificacion.setLeida(false);

        return notificacion;
    }

    // ==========================================
    // PRUEBAS UNITARIAS DEL SERVICIO DE MASCOTAS
    // ==========================================

    

    

    

    

    

    

    

    

    

    

    // ===============================================
    // PRUEBAS UNITARIAS DEL SERVICIO DE NOTIFICACIONES
    // ===============================================

    @Test
    void enviarNotificacionCorrectamente() {

        Usuario usuario = crearUsuario();
        Notificacion notificacion = crearNotificacion();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario));

        when(notificacionRepository.save(
                any(Notificacion.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Notificacion resultado =
                notificacionService.enviarNotificacion(
                        1L, notificacion
                );

        assertNotNull(resultado);
        assertEquals(usuario.getId(), resultado.getUsuarioId());
        assertNotNull(resultado.getFecha());
        assertFalse(resultado.getLeida());

        verify(notificacionRepository).save(notificacion);
    }

    @Test
    void enviarNotificacionUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> notificacionService.enviarNotificacion(
                        999L, crearNotificacion()
                )
        );

        assertEquals(
                "Usuario no encontrado",
                error.getMessage()
        );

        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }

    @Test
    void obtenerNotificacionExistente() {

        Notificacion notificacion = crearNotificacion();

        when(notificacionRepository.findById(1L))
                .thenReturn(Optional.of(notificacion));

        Optional<Notificacion> resultado =
                notificacionService.obtenerNotificacionPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals(1L, resultado.get().getId());

        verify(notificacionRepository).findById(1L);
    }

    @Test
    void obtenerNotificacionInexistente() {

        when(notificacionRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Notificacion> resultado =
                notificacionService.obtenerNotificacionPorId(999L);

        assertTrue(resultado.isEmpty());

        verify(notificacionRepository).findById(999L);
    }

    @Test
    void listarNotificacionesPorUsuario() {

        Notificacion notificacion = crearNotificacion();

        when(notificacionRepository.findByUsuarioId(1L))
                .thenReturn(List.of(notificacion));

        List<Notificacion> resultado =
                notificacionService
                        .listarNotificacionesPorUsuario(1L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getId());

        verify(notificacionRepository).findByUsuarioId(1L);
    }

    @Test
    void listarNotificacionesUsuarioSinResultados() {

        when(notificacionRepository.findByUsuarioId(999L))
                .thenReturn(List.of());

        List<Notificacion> resultado =
                notificacionService
                        .listarNotificacionesPorUsuario(999L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(notificacionRepository).findByUsuarioId(999L);
    }

    @Test
    void listarNotificacionesNoLeidas() {

        Notificacion notificacion = crearNotificacion();

        notificacion.setLeida(false);

        when(notificacionRepository
                .findByLeidaFalseAndUsuarioId(1L))
                .thenReturn(List.of(notificacion));

        List<Notificacion> resultado =
                notificacionService
                        .listarNotificacionesNoLeidas(1L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertFalse(resultado.get(0).getLeida());

        verify(notificacionRepository)
                .findByLeidaFalseAndUsuarioId(1L);
    }

    @Test
    void listarNotificacionesNoLeidasSinResultados() {

        when(notificacionRepository
                .findByLeidaFalseAndUsuarioId(1L))
                .thenReturn(List.of());

        List<Notificacion> resultado =
                notificacionService
                        .listarNotificacionesNoLeidas(1L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(notificacionRepository)
                .findByLeidaFalseAndUsuarioId(1L);
    }

    @Test
    void marcarNotificacionComoLeida() {

        Notificacion existente = crearNotificacion();

        existente.setLeida(false);

        when(notificacionRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        notificacionService.marcarComoLeida(1L);

        assertTrue(existente.getLeida());

        verify(notificacionRepository).save(existente);
    }

    @Test
    void marcarNotificacionInexistenteComoLeida() {

        when(notificacionRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertDoesNotThrow(
                () -> notificacionService.marcarComoLeida(999L)
        );

        verify(notificacionRepository, never())
                .save(any(Notificacion.class));
    }

    @Test
    void eliminarNotificacionCorrectamente() {

        doNothing()
                .when(notificacionRepository)
                .deleteById(1L);

        assertDoesNotThrow(
                () -> notificacionService.eliminarNotificacion(1L)
        );

        verify(notificacionRepository).deleteById(1L);
    }
}
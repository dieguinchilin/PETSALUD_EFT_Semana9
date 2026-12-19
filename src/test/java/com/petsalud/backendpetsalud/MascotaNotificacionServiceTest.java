
package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.entity.Usuario;

import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.NotificacionRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

import com.petsalud.backendpetsalud.service.MascotaServiceImpl;
import com.petsalud.backendpetsalud.service.NotificacionServiceImpl;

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
    private MascotaRepository mascotaRepository;

    @Mock
    private NotificacionRepository notificacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private MascotaServiceImpl mascotaService;

    @InjectMocks
    private NotificacionServiceImpl notificacionService;

    // DATOS DE PRUEBA

    private Mascota crearMascota() {

        Mascota mascota = new Mascota();

        mascota.setId(1L);
        mascota.setNombre("Ares");
        mascota.setEspecie("Perro");
        mascota.setRaza("Akita");

        return mascota;
    }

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

    @Test
    void registrarMascotaCorrectamente() {

        Usuario propietario = crearUsuario();
        Mascota mascota = crearMascota();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(propietario));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Mascota resultado =
                mascotaService.registrarMascota(mascota, 1L);

        assertNotNull(resultado);
        assertEquals("Ares", resultado.getNombre());
        assertEquals(propietario, resultado.getPropietario());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void registrarMascotaConPropietarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.registrarMascota(
                        crearMascota(), 999L
                )
        );

        assertEquals(
                "Propietario no encontrado",
                error.getMessage()
        );

        verify(mascotaRepository, never())
                .save(any(Mascota.class));
    }

    @Test
    void registrarMascotaEliminaIdAnterior() {

        Mascota mascota = crearMascota();

        mascota.setId(99L);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(crearUsuario()));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Mascota resultado =
                mascotaService.registrarMascota(mascota, 1L);

        assertNull(resultado.getId());

        verify(mascotaRepository).save(mascota);
    }

    @Test
    void obtenerMascotaExistente() {

        Mascota mascota = crearMascota();

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        Optional<Mascota> resultado =
                mascotaService.obtenerMascotaPorId(1L);

        assertTrue(resultado.isPresent());
        assertEquals("Ares", resultado.get().getNombre());

        verify(mascotaRepository).findById(1L);
    }

    @Test
    void obtenerMascotaInexistente() {

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        Optional<Mascota> resultado =
                mascotaService.obtenerMascotaPorId(999L);

        assertTrue(resultado.isEmpty());

        verify(mascotaRepository).findById(999L);
    }

    @Test
    void actualizarMascotaCorrectamente() {

        Mascota existente = crearMascota();

        Mascota actualizada = new Mascota();

        actualizada.setNombre("Max");
        actualizada.setEspecie("Perro");
        actualizada.setRaza("Labrador");

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        when(mascotaRepository.save(any(Mascota.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Mascota resultado =
                mascotaService.actualizarMascota(
                        1L, actualizada
                );

        assertNotNull(resultado);
        assertEquals("Max", resultado.getNombre());
        assertEquals("Perro", resultado.getEspecie());
        assertEquals("Labrador", resultado.getRaza());
        assertEquals(1L, resultado.getId());

        verify(mascotaRepository).save(existente);
    }

    @Test
    void actualizarMascotaInexistente() {

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> mascotaService.actualizarMascota(
                        999L, crearMascota()
                )
        );

        assertEquals(
                "Mascota no encontrada",
                error.getMessage()
        );

        verify(mascotaRepository, never())
                .save(any(Mascota.class));
    }

    @Test
    void eliminarMascotaCorrectamente() {

        doNothing()
                .when(mascotaRepository)
                .deleteById(1L);

        assertDoesNotThrow(
                () -> mascotaService.eliminarMascota(1L)
        );

        verify(mascotaRepository).deleteById(1L);
    }

    @Test
    void listarMascotasPorPropietario() {

        Mascota mascota = crearMascota();

        when(mascotaRepository.findByPropietarioId(1L))
                .thenReturn(List.of(mascota));

        List<Mascota> resultado =
                mascotaService.listarMascotasPorPropietario(1L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("Ares", resultado.get(0).getNombre());

        verify(mascotaRepository).findByPropietarioId(1L);
    }

    @Test
    void listarMascotasSinResultados() {

        when(mascotaRepository.findByPropietarioId(999L))
                .thenReturn(List.of());

        List<Mascota> resultado =
                mascotaService.listarMascotasPorPropietario(999L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());

        verify(mascotaRepository).findByPropietarioId(999L);
    }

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
        assertEquals(usuario, resultado.getUsuario());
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
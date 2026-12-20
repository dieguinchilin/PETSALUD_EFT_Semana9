package com.petsalud.veterinaria;

import com.petsalud.veterinaria.entity.*;
import com.petsalud.veterinaria.repository.*;
import com.petsalud.veterinaria.service.CitaServiceImpl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CitaServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    private Cita crearCita(String estado) {
        return Cita.builder()
                .fechaHora(LocalDateTime.now().plusDays(2))
                .motivo("Control veterinario")
                .estado(estado)
                .build();
    }

    @Test
    void consultarCitaExistente() {
        Cita cita = crearCita("Agendada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        assertEquals(cita,
                citaService.obtenerCitaPorId(1L).orElseThrow());
    }

    @Test
    void consultarCitaInexistente() {
        when(citaRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertTrue(citaService.obtenerCitaPorId(999L).isEmpty());
    }

    @Test
    void confirmarCitaCorrectamente() {
        Cita cita = crearCita("Agendada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Cita resultado =
                citaService.actualizarEstadoCita(1L, "Confirmada");

        assertEquals("Confirmada", resultado.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void marcarCitaAtendida() {
        Cita cita = crearCita("Confirmada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        assertEquals("Atendida",
                citaService.actualizarEstadoCita(
                        1L, "Atendida").getEstado());
    }

    @Test
    void rechazarEstadoInvalido() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.actualizarEstadoCita(
                        1L, "Incorrecto"));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verifyNoInteractions(citaRepository);
    }

    @Test
    void rechazarEstadoNulo() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.actualizarEstadoCita(1L, null));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }

    @Test
    void actualizarCitaInexistente() {
        when(citaRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.actualizarEstadoCita(
                        999L, "Confirmada"));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    @Test
    void cancelarCitaConservandoHistorial() {
        Cita cita = crearCita("Agendada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        citaService.cancelarCita(1L);

        assertEquals("Cancelada", cita.getEstado());

        verify(citaRepository).save(cita);
        verify(citaRepository, never()).delete(any(Cita.class));
        verify(citaRepository, never()).deleteById(anyLong());
    }

    @Test
    void impedirReactivarCitaCancelada() {
        Cita cita = crearCita("Cancelada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.actualizarEstadoCita(
                        1L, "Agendada"));

        assertEquals(HttpStatus.CONFLICT,
                error.getStatusCode());

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void cancelarCitaYaCancelada() {
        Cita cita = crearCita("Cancelada");

        when(citaRepository.findById(1L))
                .thenReturn(Optional.of(cita));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        citaService.cancelarCita(1L);

        assertEquals("Cancelada", cita.getEstado());
        verify(citaRepository).save(cita);
    }

    @Test
    void listarCitasPorMascota() {
        List<Cita> citas = List.of(crearCita("Agendada"));

        when(citaRepository.findByMascotaId(1L))
                .thenReturn(citas);

        assertEquals(citas,
                citaService.listarCitasPorMascota(1L));
    }

    @Test
    void listarCitasPorVeterinario() {
        List<Cita> citas = List.of(crearCita("Confirmada"));

        when(citaRepository.findByVeterinarioId(1L))
                .thenReturn(citas);

        assertEquals(citas,
                citaService.listarCitasPorVeterinario(1L));
    }

    @Test
    void listarCitasEntreFechas() {
        LocalDateTime inicio = LocalDateTime.now();
        LocalDateTime fin = inicio.plusDays(7);

        List<Cita> citas = List.of(crearCita("Agendada"));

        when(citaRepository.findByFechaHoraBetween(inicio, fin))
                .thenReturn(citas);

        assertEquals(citas,
                citaService.listarCitasEntreFechas(inicio, fin));
    }

    @Test
    void rechazarVeterinarioInexistente() {
        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(new Mascota()));

        when(usuarioRepository.findVeterinarioById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 999L,
                        LocalDateTime.now().plusDays(2),
                        "Control"));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    @Test
    void rechazarUsuarioQueNoEsVeterinario() {
        Usuario usuario = new Usuario();
        usuario.setRol("CLIENTE");

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(new Mascota()));

        when(usuarioRepository.findVeterinarioById(1L))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L,
                        LocalDateTime.now().plusDays(2),
                        "Control"));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verify(citaRepository, never()).save(any(Cita.class));
    }

    @Test
    void permitirHorarioDeCitaCancelada() {
        LocalDateTime fecha = LocalDateTime.now().plusDays(2);

        Usuario veterinario = new Usuario();
        veterinario.setRol("VETERINARIO");

        Cita cancelada = Cita.builder()
                .fechaHora(fecha)
                .estado("Cancelada")
                .build();

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(new Mascota()));

        when(usuarioRepository.findVeterinarioById(1L))
                .thenReturn(Optional.of(veterinario));

        when(citaRepository.findByVeterinarioId(1L))
                .thenReturn(List.of(cancelada));

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Cita resultado = citaService.agendarCita(
                1L, 1L, fecha, "Nuevo control");

        assertEquals("Agendada", resultado.getEstado());
        assertEquals(fecha, resultado.getFechaHora());
    }

    @Test
    void rechazarFechaNula() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L, null, "Control"));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }

    @Test
    void rechazarMotivoNulo() {
        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L,
                        LocalDateTime.now().plusDays(2),
                        null));

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }
}

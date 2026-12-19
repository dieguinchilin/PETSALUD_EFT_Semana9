package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.service.*;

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
class ValidacionesServiceTest {

    @Mock
    private CitaRepository citaRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @InjectMocks
    private CitaServiceImpl citaService;

    @InjectMocks
    private ExpedienteMedicoServiceImpl expedienteService;

    private void prepararDatos() {

        Mascota mascota = new Mascota();
        mascota.setId(1L);

        Usuario veterinario = new Usuario();
        veterinario.setId(1L);
        veterinario.setNombre("Veterinario de prueba");

        // Asigna el rol veterinario utilizando el tipo
        // de enumeracion definido en la entidad Usuario.
        asignarRolVeterinario(veterinario);

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota));

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(veterinario));
    }

    private void asignarRolVeterinario(Usuario usuario) {
        try {
            Class<?> tipoRol = Usuario.class
                    .getMethod("getRol")
                    .getReturnType();

            Object rol = tipoRol
                    .getMethod("valueOf", String.class)
                    .invoke(null, "VETERINARIO");

            Usuario.class
                    .getMethod("setRol", tipoRol)
                    .invoke(usuario, rol);

        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(
                    "No se pudo asignar el rol VETERINARIO", e
            );
        }
    }

    private ExpedienteMedico registroCompleto() {

        return ExpedienteMedico.builder()
                .descripcion("Control veterinario")
                .diagnostico("Mascota saludable")
                .tratamiento("Control preventivo")
                .build();
    }

    @Test
    void agendarCitaCorrectamente() {

        prepararDatos();

        when(citaRepository.findByVeterinarioId(1L))
                .thenReturn(List.of());

        when(citaRepository.save(any(Cita.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Cita cita = citaService.agendarCita(
                1L, 1L,
                LocalDateTime.now().plusDays(2),
                "Control general"
        );

        assertNotNull(cita);
        assertEquals("Agendada", cita.getEstado());

        verify(citaRepository).save(any(Cita.class));
    }

    @Test
    void rechazarHorarioOcupado() {

        prepararDatos();

        LocalDateTime fecha =
                LocalDateTime.now().plusDays(2);

        Cita citaExistente = Cita.builder()
                .fechaHora(fecha)
                .estado("Agendada")
                .build();

        when(citaRepository.findByVeterinarioId(1L))
                .thenReturn(List.of(citaExistente));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L, fecha, "Control"
                )
        );

        assertEquals(HttpStatus.CONFLICT,
                error.getStatusCode());

        verify(citaRepository, never())
                .save(any(Cita.class));
    }

    @Test
    void rechazarFechaPasada() {

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L,
                        LocalDateTime.now().minusDays(1),
                        "Control"
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }

    @Test
    void rechazarMotivoVacio() {

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        1L, 1L,
                        LocalDateTime.now().plusDays(2),
                        ""
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }

    @Test
    void rechazarMascotaInexistente() {

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> citaService.agendarCita(
                        999L, 1L,
                        LocalDateTime.now().plusDays(2),
                        "Control"
                )
        );

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    @Test
    void guardarExpedienteCompleto() {

        prepararDatos();

        when(expedienteMedicoRepository.save(
                any(ExpedienteMedico.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ExpedienteMedico resultado =
                expedienteService.agregarRegistro(
                        1L, 1L, registroCompleto()
                );

        assertNotNull(resultado);
        assertNotNull(resultado.getFecha());
        assertNotNull(resultado.getMascota());
        assertNotNull(resultado.getVeterinario());

        verify(expedienteMedicoRepository)
                .save(any(ExpedienteMedico.class));
    }

    @Test
    void rechazarDescripcionVacia() {

        ExpedienteMedico registro = registroCompleto();
        registro.setDescripcion("");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> expedienteService.agregarRegistro(
                        1L, 1L, registro
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verify(expedienteMedicoRepository, never())
                .save(any(ExpedienteMedico.class));
    }

    @Test
    void rechazarDiagnosticoVacio() {

        ExpedienteMedico registro = registroCompleto();
        registro.setDiagnostico("");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> expedienteService.agregarRegistro(
                        1L, 1L, registro
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verify(expedienteMedicoRepository, never())
                .save(any(ExpedienteMedico.class));
    }

    @Test
    void rechazarTratamientoVacio() {

        ExpedienteMedico registro = registroCompleto();
        registro.setTratamiento("");

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> expedienteService.agregarRegistro(
                        1L, 1L, registro
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        verify(expedienteMedicoRepository, never())
                .save(any(ExpedienteMedico.class));
    }

    @Test
    void rechazarExpedienteNulo() {

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> expedienteService.agregarRegistro(
                        1L, 1L, null
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST,
                error.getStatusCode());
    }
}
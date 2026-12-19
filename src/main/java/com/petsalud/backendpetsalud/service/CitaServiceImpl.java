
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.CitaRepository;
import com.petsalud.backendpetsalud.repository.MascotaRepository;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class CitaServiceImpl implements CitaService {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public Cita agendarCita(
            Long mascotaId,
            Long veterinarioId,
            LocalDateTime fechaHora,
            String motivo) {

        if (fechaHora == null || fechaHora.isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La fecha de la cita debe ser futura"
            );
        }

        if (motivo == null || motivo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El motivo de la cita es obligatorio"
            );
        }

        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Mascota no encontrada"
                ));

        Usuario veterinario = usuarioRepository.findById(veterinarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veterinario no encontrado"
                ));

        if(veterinario.getRol()!=com.petsalud.backendpetsalud.entity.Rol.VETERINARIO) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Usuario no es veterinario");
        // Validar disponibilidad del veterinario
        boolean horarioOcupado =
                citaRepository.findByVeterinarioId(veterinarioId)
                        .stream()
                        .anyMatch(cita ->
                                fechaHora.equals(cita.getFechaHora())
                                && !"Cancelada".equalsIgnoreCase(
                                        cita.getEstado()
                                )
                        );

        if (horarioOcupado) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El veterinario ya tiene una cita en ese horario"
            );
        }

        Cita cita = Cita.builder()
                .mascota(mascota)
                .veterinario(veterinario)
                .fechaHora(fechaHora)
                .motivo(motivo)
                .estado("Agendada")
                .build();

        return citaRepository.save(cita);
    }

    @Override
    public Optional<Cita> obtenerCitaPorId(Long id) {
        return citaRepository.findById(id);
    }

    @Override
    public Cita actualizarEstadoCita(
            Long id,
            String nuevoEstado) {

        if (nuevoEstado == null || !java.util.Set.of("Agendada","Confirmada","Atendida","Cancelada").contains(nuevoEstado)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado es obligatorio"
            );
        }

        return citaRepository.findById(id).map(cita -> {

            if ("Cancelada".equals(cita.getEstado()) && !"Cancelada".equals(nuevoEstado)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cita cancelada");
            cita.setEstado(nuevoEstado);

            return citaRepository.save(cita);

        }).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Cita no encontrada"
        ));
    }

    @Override
    public void cancelarCita(Long id) {
        actualizarEstadoCita(id, "Cancelada");
    }

    @Override
    public List<Cita> listarCitasPorMascota(Long mascotaId) {
        return citaRepository.findByMascotaId(mascotaId);
    }

    @Override
    public List<Cita> listarCitasPorVeterinario(Long veterinarioId) {
        return citaRepository.findByVeterinarioId(veterinarioId);
    }

    @Override
    public List<Cita> listarCitasEntreFechas(
            LocalDateTime inicio,
            LocalDateTime fin) {

        return citaRepository.findByFechaHoraBetween(inicio, fin);
    }
}

package com.petsalud.veterinaria.service;

import com.petsalud.veterinaria.entity.ExpedienteMedico;
import com.petsalud.veterinaria.entity.Mascota;
import com.petsalud.veterinaria.entity.Usuario;
import com.petsalud.veterinaria.repository.ExpedienteMedicoRepository;
import com.petsalud.veterinaria.repository.MascotaRepository;
import com.petsalud.veterinaria.repository.UsuarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ExpedienteMedicoServiceImpl implements ExpedienteMedicoService {

    @Autowired
    private ExpedienteMedicoRepository expedienteMedicoRepository;

    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public ExpedienteMedico agregarRegistro(
            Long mascotaId,
            Long veterinarioId,
            ExpedienteMedico registro) {

        if (registro == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El registro medico es obligatorio"
            );
        }

        if (registro.getDescripcion() == null
                || registro.getDescripcion().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La descripcion es obligatoria"
            );
        }

        if (registro.getDiagnostico() == null
                || registro.getDiagnostico().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El diagnostico es obligatorio"
            );
        }

        if (registro.getTratamiento() == null
                || registro.getTratamiento().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tratamiento es obligatorio"
            );
        }

        Mascota mascota = mascotaRepository.findById(mascotaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Mascota no encontrada"
                ));

        Usuario veterinario = usuarioRepository.findVeterinarioById(veterinarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Veterinario no encontrado"
                ));

        registro.setId(null);
        registro.setMascota(mascota);
        registro.setVeterinarioId(veterinario.getId());
        registro.setFecha(LocalDateTime.now());

        return expedienteMedicoRepository.save(registro);
    }

    @Override
    public Optional<ExpedienteMedico> obtenerRegistroPorId(Long id) {

        return expedienteMedicoRepository.findById(id);
    }

    @Override
    public List<ExpedienteMedico> listarRegistrosPorMascota(
            Long mascotaId) {

        return expedienteMedicoRepository.findByMascotaId(mascotaId);
    }

    @Override
    public void eliminarRegistro(Long id) {

        expedienteMedicoRepository.deleteById(id);
    }
}

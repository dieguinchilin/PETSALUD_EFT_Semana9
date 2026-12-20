package com.petsalud.comercial.service;

import com.petsalud.comercial.entity.Recompensa;

import java.util.List;
import java.util.Optional;

public interface RecompensaService {
    Recompensa agregarRecompensa(Long usuarioId, Recompensa recompensa);
    Optional<Recompensa> obtenerRecompensaPorId(Long id);
    List<Recompensa> listarRecompensasPorUsuario(Long usuarioId);
    void eliminarRecompensa(Long id);
}

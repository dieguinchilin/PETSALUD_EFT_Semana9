package com.petsalud.usuarios.controller;

import com.petsalud.usuarios.repository.UsuarioRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@RestController
@RequestMapping("/api/veterinarios")
public class VeterinarioConsultaController {

    private final UsuarioRepository usuarios;

    public VeterinarioConsultaController(
            UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/{id}")
    public Map<String, Object> consultar(@PathVariable Long id) {

        var usuario = usuarios.findById(id)
            .filter(u -> "VETERINARIO".equals(u.getRol().name()))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Veterinario no encontrado"));

        return Map.of(
            "id", usuario.getId(),
            "rol", usuario.getRol().name()
        );
    }
}

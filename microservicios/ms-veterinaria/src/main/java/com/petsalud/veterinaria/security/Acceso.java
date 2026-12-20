package com.petsalud.veterinaria.security;

import com.petsalud.veterinaria.entity.*;
import com.petsalud.veterinaria.repository.*;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Component
public class Acceso {

    private final UsuarioRepository usuarios;
    private final MascotaRepository mascotas;

    public Acceso(UsuarioRepository usuarios,
                  MascotaRepository mascotas) {
        this.usuarios = usuarios;
        this.mascotas = mascotas;
    }

    private boolean rol(String nombre) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> nombre.equals(a.getAuthority()));
    }

    public boolean admin() {
        return rol("ADMIN");
    }

    public boolean propio(Long id) {
        if (id == null) return false;
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) return false;

        try {
            return usuarios.findById(id)
                .map(u -> auth.getName().equalsIgnoreCase(u.getEmail()))
                .orElse(false);
        } catch (ResponseStatusException e) {
            if (e.getStatusCode().value() == 403) return false;
            throw e;
        }
    }

    public void exigir(boolean permitido) {
        if (!permitido)
            throw new AccessDeniedException("Acceso denegado");
    }

    public void usuarioId(Long id) {
        exigir(admin() || propio(id));
    }

    public void veterinarioId(Long id) {
        exigir(admin() || (rol("VETERINARIO") && propio(id)));
    }

    public boolean mascota(Mascota m) {
        return m != null &&
            (admin() || propio(m.getPropietarioId()));
    }

    public void mascotaId(Long id) {
        var m = mascotas.findById(id).orElseThrow(
            () -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Mascota no encontrada"));
        exigir(mascota(m));
    }

    public boolean cita(Cita c) {
        return c != null &&
            (admin() ||
             (rol("VETERINARIO") && propio(c.getVeterinarioId())) ||
             mascota(c.getMascota()));
    }

    public boolean expediente(ExpedienteMedico e) {
        return e != null &&
            (admin() ||
             (rol("VETERINARIO") && propio(e.getVeterinarioId())) ||
             mascota(e.getMascota()));
    }
}

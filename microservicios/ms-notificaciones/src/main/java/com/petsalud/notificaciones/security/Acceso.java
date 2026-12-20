package com.petsalud.notificaciones.security;

import com.petsalud.notificaciones.repository.UsuarioRepository;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Acceso {

    private final UsuarioRepository usuarios;

    public Acceso(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public boolean admin() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
            .anyMatch(a -> "ADMIN".equals(a.getAuthority()));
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

    public boolean usuario(Long id) {
        return admin() || propio(id);
    }

    public void exigir(boolean permitido) {
        if (!permitido)
            throw new AccessDeniedException("Acceso denegado");
    }

    public void usuarioId(Long id) {
        exigir(usuario(id));
    }
}

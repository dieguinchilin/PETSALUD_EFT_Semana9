package com.petsalud.usuarios.security;

import com.petsalud.usuarios.entity.Usuario;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;

@Component
public class Acceso {

    public boolean rol(String rol) {
        var auth = SecurityContextHolder.getContext()
                .getAuthentication();

        return auth != null &&
                auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(rol));
    }

    public boolean propio(Usuario usuario) {
        var auth = SecurityContextHolder.getContext()
                .getAuthentication();

        return usuario != null && auth != null &&
                usuario.getEmail().equals(auth.getName());
    }

    public boolean usuario(Usuario usuario) {
        return rol("ADMIN") || propio(usuario);
    }

    public void exigir(boolean autorizado) {
        if (!autorizado) {
            throw new AccessDeniedException(
                    "Recurso no autorizado");
        }
    }
}

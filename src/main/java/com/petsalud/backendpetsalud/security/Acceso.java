package com.petsalud.backendpetsalud.security;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import org.springframework.stereotype.Component;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Component
public class Acceso {
 private final UsuarioRepository usuarios; private final MascotaRepository mascotas;
 public Acceso(UsuarioRepository usuarios,MascotaRepository mascotas){this.usuarios=usuarios;this.mascotas=mascotas;}
 public boolean rol(String r){var a=SecurityContextHolder.getContext().getAuthentication();return a!=null&&a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals(r));}
 public boolean propio(Usuario u){var a=SecurityContextHolder.getContext().getAuthentication();return u!=null&&a!=null&&u.getEmail().equals(a.getName());}
 public boolean usuario(Usuario u){return rol("ADMIN")||propio(u);}
 public boolean mascota(Mascota m){return m!=null&&(rol("ADMIN")||propio(m.getPropietario()));}
 public boolean cita(Cita c){return mascota(c.getMascota())||(rol("VETERINARIO")&&propio(c.getVeterinario()));}
 public boolean expediente(ExpedienteMedico e){return mascota(e.getMascota())||(rol("VETERINARIO")&&propio(e.getVeterinario()));}
 public void exigir(boolean ok){if(!ok)throw new AccessDeniedException("Recurso no autorizado");}
 public void usuarioId(Long id){if(!rol("ADMIN"))exigir(usuario(usuarios.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND))));}
 public void mascotaId(Long id){if(!rol("ADMIN"))exigir(mascota(mascotas.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND))));}
 public void veterinarioId(Long id){usuarioId(id);}
}

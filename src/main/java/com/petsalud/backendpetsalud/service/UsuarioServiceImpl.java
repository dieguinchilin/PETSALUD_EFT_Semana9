
package com.petsalud.backendpetsalud.service;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Usuario registrarUsuario(Usuario usuario) {

        Optional<Usuario> usuarioExistente =
                usuarioRepository.findByEmail(usuario.getEmail());

        if (usuarioExistente.isPresent()) {
            throw new IllegalArgumentException(
                    "El email ya esta registrado");
        }

        if (usuario.getPassword() == null ||
                usuario.getPassword().isBlank()) {
            throw new IllegalArgumentException(
                    "La password es obligatoria");
        }

        // Impedir registros con roles privilegiados
        if (usuario.getRol() == null ||
                !"CLIENTE".equals(usuario.getRol().toString())) {
            throw new IllegalArgumentException(
                    "Solo se permite registrar clientes");
        }

        // Generar hash seguro con BCrypt
        usuario.setPassword(
                passwordEncoder.encode(usuario.getPassword())
        );

        // Permitir que la base de datos genere el ID
        usuario.setId(null);

        return usuarioRepository.save(usuario);
    }

    @Override
    public Optional<Usuario> obtenerUsuarioPorId(Long id) {
        return usuarioRepository.findById(id);
    }

    @Override
    public Optional<Usuario> obtenerUsuarioPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Override
    public Usuario actualizarUsuario(
            Long id, Usuario usuarioActualizado) {

        return usuarioRepository.findById(id).map(usuario -> {

            usuario.setNombre(usuarioActualizado.getNombre());
            usuario.setApellido(usuarioActualizado.getApellido());
            usuario.setTelefono(usuarioActualizado.getTelefono());
            usuario.setDireccion(usuarioActualizado.getDireccion());

            return usuarioRepository.save(usuario);

        }).orElseThrow(() ->
                new IllegalArgumentException("Usuario no encontrado"));
    }

    @Override
    public void eliminarUsuario(Long id) {
        usuarioRepository.deleteById(id);
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
}
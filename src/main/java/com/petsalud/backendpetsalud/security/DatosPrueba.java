package com.petsalud.backendpetsalud.security;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@Profile("datos-prueba")
public class DatosPrueba implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(DatosPrueba.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;

    public DatosPrueba(
            UsuarioRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        if (repository.findByEmail(
                "veterinario@petsalud.cl").isEmpty()) {

            String password =
                    System.getenv("PETSALUD_VET_PASSWORD");

            if (password == null || password.isBlank()) {
                logger.warn("Variable PETSALUD_VET_PASSWORD no configurada");
                return;
            }

            Usuario veterinario = new Usuario();

            veterinario.setNombre("Veterinario");
            veterinario.setApellido("Prueba");
            veterinario.setEmail("veterinario@petsalud.cl");
            veterinario.setPassword(
                    passwordEncoder.encode(password));
            veterinario.setRol(Rol.VETERINARIO);

            repository.save(veterinario);

            logger.info("Veterinario creado - ID: {}",
                    veterinario.getId());
        }
    }
}
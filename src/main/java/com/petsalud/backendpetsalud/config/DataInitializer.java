
package com.petsalud.backendpetsalud.config;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.entity.Rol;
import com.petsalud.backendpetsalud.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
@Profile("pruebas")
public class DataInitializer {

    private static final Logger logger =
            LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    public CommandLineRunner inicializarDatos(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (usuarioRepository
                    .findByEmail("veterinario@petsalud.cl")
                    .isEmpty()) {

                String password = System.getenv(
                        "PETSALUD_VET_PASSWORD");

                if (password == null || password.isBlank()) {
                    logger.warn(
                        "Variable PETSALUD_VET_PASSWORD no configurada"
                    );
                    return;
                }

                Usuario veterinario = Usuario.builder()
                        .email("veterinario@petsalud.cl")
                        .password(passwordEncoder.encode(password))
                        .nombre("Carlos")
                        .apellido("Veterinario")
                        .telefono("912345678")
                        .direccion("Santiago")
                        .rol(Rol.VETERINARIO)
                        .build();

                usuarioRepository.save(veterinario);

                logger.info(
                    "Veterinario de prueba creado correctamente"
                );
            }
            String adminPassword=System.getenv("PETSALUD_ADMIN_PASSWORD");
            if(adminPassword!=null && !adminPassword.isBlank() && usuarioRepository.findByEmail("admin@petsalud.cl").isEmpty()) usuarioRepository.save(Usuario.builder().email("admin@petsalud.cl").password(passwordEncoder.encode(adminPassword)).rol(Rol.ADMIN).nombre("Admin").build());
        };
    }
}
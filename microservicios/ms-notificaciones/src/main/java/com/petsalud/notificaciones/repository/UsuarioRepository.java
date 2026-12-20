package com.petsalud.notificaciones.repository;

import com.petsalud.notificaciones.entity.Usuario;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Optional;

@Component
public class UsuarioRepository {

    private final RestClient cliente;

    public UsuarioRepository(
        @Value("${usuarios.url:http://localhost:8084}") String url) {
        this.cliente = RestClient.builder().baseUrl(url).build();
    }

    public Optional<Usuario> findById(Long id) {
        return consultar("/api/usuarios/{id}", id);
    }

    public Optional<Usuario> findVeterinarioById(Long id) {
        return consultar("/api/veterinarios/{id}", id);
    }

    private Optional<Usuario> consultar(String ruta, Long id) {

        var auth = SecurityContextHolder.getContext().getAuthentication();

        if (!(auth instanceof JwtAuthenticationToken jwt)) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "JWT requerido");
        }

        try {
            return Optional.ofNullable(
                cliente.get()
                    .uri(ruta, id)
                    .headers(h -> h.setBearerAuth(
                        jwt.getToken().getTokenValue()))
                    .retrieve()
                    .body(Usuario.class)
            );
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(
                e.getStatusCode(), "Consulta de usuario rechazada");
        } catch (ResourceAccessException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Microservicio de usuarios no disponible");
        }
    }
}

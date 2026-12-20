package com.petsalud.usuarios;

import com.petsalud.usuarios.controller.*;
import com.petsalud.usuarios.entity.*;
import com.petsalud.usuarios.repository.*;
import com.petsalud.usuarios.service.*;
import com.petsalud.usuarios.security.Acceso;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.springframework.security.authentication.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControladoresCoberturaTest {

    @Mock private Acceso acceso;
    @Mock private UsuarioService usuarioService;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private AuthenticationManager manager;
    @Mock private JwtEncoder encoder;
    @InjectMocks private UsuarioController usuarioController;
    @InjectMocks private AuthController authController;
    @BeforeEach
    void configurarPeticion() {
        MockHttpServletRequest request =
                new MockHttpServletRequest();

        request.setScheme("http");
        request.setServerName("localhost");
        request.setServerPort(8080);

        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(request));
    }

    @AfterEach
    void limpiarPeticion() {
        RequestContextHolder.resetRequestAttributes();
    }

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Cliente");
        u.setApellido("Prueba");
        u.setEmail("cliente@petsalud.cl");
        u.setRol(Rol.CLIENTE);
        return u;
    }
    @Test
    void registrarUsuario201() {
        Usuario u = usuario();

        when(usuarioService.registrarUsuario(u))
                .thenReturn(u);

        var respuesta =
                usuarioController.registrarUsuario(u);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("actualizar"));
        assertTrue(respuesta.getBody().hasLink("eliminar"));
    }

    @Test
    void obtenerUsuario200() {
        Usuario u = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(u));

        when(acceso.usuario(u)).thenReturn(true);

        when(usuarioService.obtenerUsuarioPorId(1L))
                .thenReturn(Optional.of(u));

        assertEquals(HttpStatus.OK,
                usuarioController.obtenerUsuarioPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerUsuario404Repositorio() {
        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> usuarioController.obtenerUsuarioPorId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void obtenerUsuario404Servicio() {
        Usuario u = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(u));

        when(acceso.usuario(u)).thenReturn(true);

        when(usuarioService.obtenerUsuarioPorId(1L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                usuarioController.obtenerUsuarioPorId(1L)
                        .getStatusCode());
    }

    @Test
    void actualizarUsuario200() {
        Usuario u = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(u));

        when(acceso.usuario(u)).thenReturn(true);

        when(usuarioService.actualizarUsuario(1L, u))
                .thenReturn(u);

        assertEquals(HttpStatus.OK,
                usuarioController.actualizarUsuario(1L, u)
                        .getStatusCode());

        verify(usuarioService).actualizarUsuario(1L, u);
    }

    @Test
    void eliminarUsuario204() {
        Usuario u = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(u));

        when(acceso.usuario(u)).thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT,
                usuarioController.eliminarUsuario(1L)
                        .getStatusCode());

        verify(usuarioService).eliminarUsuario(1L);
    }

    @Test
    void listarUsuarios200() {
        when(usuarioService.listarUsuarios())
                .thenReturn(List.of(usuario()));

        var respuesta = usuarioController.listarUsuarios();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }



    @Test
    void loginCorrectoGeneraToken() {
        var autenticacion =
                new UsernamePasswordAuthenticationToken(
                        "cliente@petsalud.cl",
                        null,
                        List.of(new SimpleGrantedAuthority(
                                "ROLE_CLIENTE")));

        when(manager.authenticate(any()))
                .thenReturn(autenticacion);

        Jwt jwt = Jwt.withTokenValue("token-jwt-prueba")
                .header("alg", "HS256")
                .claim("sub", "cliente@petsalud.cl")
                .build();

        when(encoder.encode(any(JwtEncoderParameters.class)))
                .thenReturn(jwt);

        var respuesta = authController.login(
                new AuthController.Login(
                        "cliente@petsalud.cl", "Clave123"));

        assertEquals("token-jwt-prueba",
                respuesta.get("token"));

        assertEquals("Bearer",
                respuesta.get("tokenType"));

        assertEquals(3600,
                respuesta.get("expiresIn"));

        var captor = org.mockito.ArgumentCaptor
                .forClass(JwtEncoderParameters.class);

        verify(encoder).encode(captor.capture());

        var claims = captor.getValue().getClaims();

        assertEquals("cliente@petsalud.cl",
                claims.getSubject());

        assertEquals(List.of("ROLE_CLIENTE"),
                claims.getClaims().get("roles"));

        assertEquals(3600L,
                java.time.Duration.between(
                        claims.getIssuedAt(),
                        claims.getExpiresAt()).getSeconds());
    }

    @Test
    void loginIncorrectoRechazado() {
        when(manager.authenticate(any()))
                .thenThrow(new BadCredentialsException(
                        "Credenciales incorrectas"));

        var solicitud = new AuthController.Login(
                "cliente@petsalud.cl", "incorrecta");

        assertThrows(
                BadCredentialsException.class,
                () -> authController.login(solicitud));

        verifyNoInteractions(encoder);
    }

    @Test
    void rechazarAccesoUsuario403() {
        Usuario u = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(u));

        when(acceso.usuario(u)).thenReturn(false);

        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(acceso).exigir(false);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> usuarioController.obtenerUsuarioPorId(1L));

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());

        verifyNoInteractions(usuarioService);
    }

}

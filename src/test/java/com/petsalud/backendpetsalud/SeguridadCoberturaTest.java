package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.security.Acceso;
import com.petsalud.backendpetsalud.security.UsuarioDetails;
import com.petsalud.backendpetsalud.security.UsuarioDetailsService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeguridadCoberturaTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private MascotaRepository mascotaRepository;

    @InjectMocks
    private Acceso acceso;

    @InjectMocks
    private UsuarioDetailsService usuarioDetailsService;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    // ========================================
    // DATOS DE PRUEBA
    // ========================================

    private Usuario usuario(String email, Rol rol) {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Usuario");
        u.setApellido("Prueba");
        u.setEmail(email);
        u.setPassword("hash-de-prueba");
        u.setRol(rol);
        return u;
    }

    private Usuario cliente() {
        return usuario("cliente@petsalud.cl", Rol.CLIENTE);
    }

    private Usuario veterinario() {
        return usuario("vet@petsalud.cl", Rol.VETERINARIO);
    }

    private Mascota mascota(Usuario propietario) {
        Mascota m = new Mascota();
        m.setId(1L);
        m.setPropietario(propietario);
        return m;
    }

    private Cita cita() {
        Cita c = new Cita();
        c.setId(1L);
        c.setMascota(mascota(cliente()));
        c.setVeterinario(veterinario());
        return c;
    }

    private ExpedienteMedico expediente() {
        ExpedienteMedico e = new ExpedienteMedico();
        e.setId(1L);
        e.setMascota(mascota(cliente()));
        e.setVeterinario(veterinario());
        return e;
    }

    private void autenticar(String email, String rol) {

        var autenticacion =
                new UsernamePasswordAuthenticationToken(
                        email,
                        null,
                        List.of(new SimpleGrantedAuthority(rol))
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacion);
    }

    // ========================================
    // VALIDACION DE ROLES
    // ========================================

    @Test
    void rolSinAutenticacion() {

        SecurityContextHolder.clearContext();

        assertFalse(acceso.rol("ADMIN"));
    }

    @Test
    void rolAdministradorCorrecto() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertTrue(acceso.rol("ADMIN"));
    }

    @Test
    void rolClienteNoEsAdministrador() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertFalse(acceso.rol("ADMIN"));
    }

    @Test
    void rolVeterinarioCorrecto() {

        autenticar("vet@petsalud.cl", "VETERINARIO");

        assertTrue(acceso.rol("VETERINARIO"));
    }

    // ========================================
    // VALIDACION DE PROPIETARIOS
    // ========================================

    @Test
    void propietarioNulo() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertFalse(acceso.propio(null));
    }

    @Test
    void propietarioSinAutenticacion() {

        SecurityContextHolder.clearContext();

        assertFalse(acceso.propio(cliente()));
    }

    @Test
    void propietarioCorrecto() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertTrue(acceso.propio(cliente()));
    }

    @Test
    void propietarioIncorrecto() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        assertFalse(acceso.propio(cliente()));
    }

    // ========================================
    // ACCESO A USUARIOS
    // ========================================

    @Test
    void administradorPuedeConsultarUsuario() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertTrue(acceso.usuario(cliente()));
    }

    @Test
    void clientePuedeConsultarSusDatos() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertTrue(acceso.usuario(cliente()));
    }

    @Test
    void clienteNoPuedeConsultarDatosAjenos() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        assertFalse(acceso.usuario(cliente()));
    }

    // ========================================
    // ACCESO A MASCOTAS
    // ========================================

    @Test
    void mascotaNulaRechazada() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertFalse(acceso.mascota(null));
    }

    @Test
    void administradorPuedeConsultarMascota() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertTrue(acceso.mascota(mascota(cliente())));
    }

    @Test
    void clientePuedeConsultarSuMascota() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertTrue(acceso.mascota(mascota(cliente())));
    }

    @Test
    void clienteNoPuedeConsultarMascotaAjena() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        assertFalse(acceso.mascota(mascota(cliente())));
    }

    // ========================================
    // ACCESO A CITAS
    // ========================================

    @Test
    void clientePuedeConsultarSuCita() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertTrue(acceso.cita(cita()));
    }

    @Test
    void veterinarioPuedeConsultarCitaAsignada() {

        autenticar("vet@petsalud.cl", "VETERINARIO");

        assertTrue(acceso.cita(cita()));
    }

    @Test
    void veterinarioNoPuedeConsultarCitaAjena() {

        autenticar("otrovet@petsalud.cl", "VETERINARIO");

        assertFalse(acceso.cita(cita()));
    }

    @Test
    void clienteNoPuedeConsultarCitaAjena() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        assertFalse(acceso.cita(cita()));
    }

    @Test
    void administradorPuedeConsultarCita() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertTrue(acceso.cita(cita()));
    }

    // ========================================
    // ACCESO A EXPEDIENTES MEDICOS
    // ========================================

    @Test
    void clientePuedeConsultarSuExpediente() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        assertTrue(acceso.expediente(expediente()));
    }

    @Test
    void veterinarioPuedeConsultarExpedienteAsignado() {

        autenticar("vet@petsalud.cl", "VETERINARIO");

        assertTrue(acceso.expediente(expediente()));
    }

    @Test
    void veterinarioNoPuedeConsultarExpedienteAjeno() {

        autenticar("otrovet@petsalud.cl", "VETERINARIO");

        assertFalse(acceso.expediente(expediente()));
    }

    @Test
    void clienteNoPuedeConsultarExpedienteAjeno() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        assertFalse(acceso.expediente(expediente()));
    }

    @Test
    void administradorPuedeConsultarExpediente() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertTrue(acceso.expediente(expediente()));
    }

    // ========================================
    // VALIDACION DE AUTORIZACION
    // ========================================

    @Test
    void exigirAccesoPermitido() {

        assertDoesNotThrow(() -> acceso.exigir(true));
    }

    @Test
    void exigirAccesoDenegado() {

        var error = assertThrows(
                AccessDeniedException.class,
                () -> acceso.exigir(false));

        assertEquals(
                "Recurso no autorizado",
                error.getMessage());
    }

    // ========================================
    // VALIDACION DE USUARIO POR ID
    // ========================================

    @Test
    void administradorPuedeAccederPorId() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertDoesNotThrow(() -> acceso.usuarioId(1L));

        verifyNoInteractions(usuarioRepository);
    }

    @Test
    void clientePuedeAccederASuId() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente()));

        assertDoesNotThrow(() -> acceso.usuarioId(1L));

        verify(usuarioRepository).findById(1L);
    }

    @Test
    void clienteNoPuedeAccederAIdAjeno() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(cliente()));

        assertThrows(
                AccessDeniedException.class,
                () -> acceso.usuarioId(1L));
    }

    @Test
    void usuarioInexistente404() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> acceso.usuarioId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    // ========================================
    // VALIDACION DE MASCOTA POR ID
    // ========================================

    @Test
    void administradorPuedeAccederMascotaPorId() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertDoesNotThrow(() -> acceso.mascotaId(1L));

        verifyNoInteractions(mascotaRepository);
    }

    @Test
    void clientePuedeAccederIdDeSuMascota() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota(cliente())));

        assertDoesNotThrow(() -> acceso.mascotaId(1L));

        verify(mascotaRepository).findById(1L);
    }

    @Test
    void clienteNoPuedeAccederIdDeMascotaAjena() {

        autenticar("otro@petsalud.cl", "CLIENTE");

        when(mascotaRepository.findById(1L))
                .thenReturn(Optional.of(mascota(cliente())));

        assertThrows(
                AccessDeniedException.class,
                () -> acceso.mascotaId(1L));
    }

    @Test
    void mascotaInexistente404() {

        autenticar("cliente@petsalud.cl", "CLIENTE");

        when(mascotaRepository.findById(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> acceso.mascotaId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());
    }

    // ========================================
    // VALIDACION DE VETERINARIO POR ID
    // ========================================

    @Test
    void veterinarioPuedeAccederASuId() {

        autenticar("vet@petsalud.cl", "VETERINARIO");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(veterinario()));

        assertDoesNotThrow(
                () -> acceso.veterinarioId(1L));
    }

    @Test
    void veterinarioNoPuedeAccederAIdAjeno() {

        autenticar("otrovet@petsalud.cl", "VETERINARIO");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(veterinario()));

        assertThrows(
                AccessDeniedException.class,
                () -> acceso.veterinarioId(1L));
    }

    @Test
    void administradorPuedeAccederVeterinario() {

        autenticar("admin@petsalud.cl", "ADMIN");

        assertDoesNotThrow(
                () -> acceso.veterinarioId(1L));

        verifyNoInteractions(usuarioRepository);
    }

    // ========================================
    // PRUEBAS DE USUARIODETAILS
    // ========================================

    @Test
    void obtenerAutoridadCliente() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertEquals(1, details.getAuthorities().size());

        assertEquals("CLIENTE",
                details.getAuthorities()
                        .iterator().next().getAuthority());
    }

    @Test
    void obtenerAutoridadVeterinario() {

        UsuarioDetails details =
                new UsuarioDetails(veterinario());

        assertEquals("VETERINARIO",
                details.getAuthorities()
                        .iterator().next().getAuthority());
    }

    @Test
    void obtenerAutoridadAdministrador() {

        Usuario admin = usuario(
                "admin@petsalud.cl",
                Rol.ADMIN);

        UsuarioDetails details =
                new UsuarioDetails(admin);

        assertEquals("ADMIN",
                details.getAuthorities()
                        .iterator().next().getAuthority());
    }

    @Test
    void obtenerPasswordUsuario() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertEquals("hash-de-prueba",
                details.getPassword());
    }

    @Test
    void obtenerUsernameUsuario() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertEquals("cliente@petsalud.cl",
                details.getUsername());
    }

    @Test
    void cuentaNoExpirada() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertTrue(details.isAccountNonExpired());
    }

    @Test
    void cuentaNoBloqueada() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertTrue(details.isAccountNonLocked());
    }

    @Test
    void credencialesNoExpiradas() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertTrue(details.isCredentialsNonExpired());
    }

    @Test
    void cuentaHabilitada() {

        UsuarioDetails details =
                new UsuarioDetails(cliente());

        assertTrue(details.isEnabled());
    }

    // ========================================
    // PRUEBAS DE USUARIODETAILSSERVICE
    // ========================================

    @Test
    void cargarUsuarioExistente() {

        Usuario u = cliente();

        when(usuarioRepository.findByEmail(
                "cliente@petsalud.cl"))
                .thenReturn(Optional.of(u));

        var resultado =
                usuarioDetailsService.loadUserByUsername(
                        "cliente@petsalud.cl");

        assertNotNull(resultado);

        assertEquals("cliente@petsalud.cl",
                resultado.getUsername());

        assertEquals("hash-de-prueba",
                resultado.getPassword());

        assertEquals("CLIENTE",
                resultado.getAuthorities()
                        .iterator().next().getAuthority());

        verify(usuarioRepository)
                .findByEmail("cliente@petsalud.cl");
    }

    @Test
    void cargarVeterinarioExistente() {

        when(usuarioRepository.findByEmail(
                "vet@petsalud.cl"))
                .thenReturn(Optional.of(veterinario()));

        var resultado =
                usuarioDetailsService.loadUserByUsername(
                        "vet@petsalud.cl");

        assertEquals("vet@petsalud.cl",
                resultado.getUsername());

        assertEquals("VETERINARIO",
                resultado.getAuthorities()
                        .iterator().next().getAuthority());
    }

    @Test
    void cargarUsuarioInexistente() {

        String email = "inexistente@petsalud.cl";

        when(usuarioRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                UsernameNotFoundException.class,
                () -> usuarioDetailsService
                        .loadUserByUsername(email));

        assertEquals(
                "Usuario no encontrado con email: " + email,
                error.getMessage());

        verify(usuarioRepository).findByEmail(email);
    }
}
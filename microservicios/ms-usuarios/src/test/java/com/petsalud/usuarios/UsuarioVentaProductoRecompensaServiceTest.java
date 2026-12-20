package com.petsalud.usuarios;

import com.petsalud.usuarios.entity.*;
import com.petsalud.usuarios.repository.*;
import com.petsalud.usuarios.service.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioVentaProductoRecompensaServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;




    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;




    // DATOS DE PRUEBA

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Cliente");
        usuario.setApellido("Prueba");
        usuario.setEmail("cliente@petsalud.cl");
        usuario.setPassword("ClavePrueba123");
        usuario.setRol(Rol.CLIENTE);
        usuario.setTelefono("912345678");
        usuario.setDireccion("Santiago");
        return usuario;
    }

    

    

    

    // ========================================
    // PRUEBAS DEL SERVICIO DE USUARIOS
    // ========================================

    @Test
    void registrarUsuarioCorrectamente() {

        Usuario nuevo = usuario();

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode("ClavePrueba123"))
                .thenReturn("hash-de-prueba");

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado =
                usuarioService.registrarUsuario(nuevo);

        assertNotNull(resultado);
        assertNull(resultado.getId());
        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertEquals("hash-de-prueba", resultado.getPassword());

        verify(passwordEncoder).encode("ClavePrueba123");
        verify(usuarioRepository).save(nuevo);
    }

    @Test
    void rechazarEmailDuplicado() {

        Usuario nuevo = usuario();

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.of(usuario()));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("El email ya esta registrado",
                error.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rechazarPasswordNula() {

        Usuario nuevo = usuario();
        nuevo.setPassword(null);

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("La password es obligatoria",
                error.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void rechazarPasswordVacia() {

        Usuario nuevo = usuario();
        nuevo.setPassword("");

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("La password es obligatoria",
                error.getMessage());

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void rechazarUsuarioSinRol() {

        Usuario nuevo = usuario();
        nuevo.setRol(null);

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("Solo se permite registrar clientes",
                error.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void rechazarRegistroAdministrador() {

        Usuario nuevo = usuario();
        nuevo.setRol(Rol.ADMIN);

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("Solo se permite registrar clientes",
                error.getMessage());

        verifyNoInteractions(passwordEncoder);

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void rechazarRegistroVeterinario() {

        Usuario nuevo = usuario();
        nuevo.setRol(Rol.VETERINARIO);

        when(usuarioRepository.findByEmail(nuevo.getEmail()))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.registrarUsuario(nuevo));

        assertEquals("Solo se permite registrar clientes",
                error.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void obtenerUsuarioExistente() {

        Usuario existente = usuario();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        assertSame(existente,
                usuarioService.obtenerUsuarioPorId(1L)
                        .orElseThrow());
    }

    @Test
    void obtenerUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertTrue(usuarioService
                .obtenerUsuarioPorId(999L).isEmpty());
    }

    @Test
    void obtenerUsuarioPorEmail() {

        Usuario existente = usuario();

        when(usuarioRepository.findByEmail(existente.getEmail()))
                .thenReturn(Optional.of(existente));

        assertSame(existente,
                usuarioService.obtenerUsuarioPorEmail(
                        existente.getEmail()).orElseThrow());
    }

    @Test
    void obtenerUsuarioPorEmailInexistente() {

        when(usuarioRepository.findByEmail("noexiste@petsalud.cl"))
                .thenReturn(Optional.empty());

        assertTrue(usuarioService.obtenerUsuarioPorEmail(
                "noexiste@petsalud.cl").isEmpty());
    }

    @Test
    void actualizarUsuarioCorrectamente() {

        Usuario original = usuario();
        Usuario nuevosDatos = usuario();

        nuevosDatos.setNombre("Nombre actualizado");
        nuevosDatos.setApellido("Apellido actualizado");
        nuevosDatos.setTelefono("987654321");
        nuevosDatos.setDireccion("Puente Alto");

        // Estos datos sensibles no deben modificarse
        nuevosDatos.setRol(Rol.ADMIN);
        nuevosDatos.setPassword("OtraPassword");
        nuevosDatos.setEmail("otro@petsalud.cl");

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(original));

        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado =
                usuarioService.actualizarUsuario(1L, nuevosDatos);

        assertEquals("Nombre actualizado", resultado.getNombre());
        assertEquals("Apellido actualizado", resultado.getApellido());
        assertEquals("987654321", resultado.getTelefono());
        assertEquals("Puente Alto", resultado.getDireccion());

        assertEquals(Rol.CLIENTE, resultado.getRol());
        assertEquals("ClavePrueba123", resultado.getPassword());
        assertEquals("cliente@petsalud.cl", resultado.getEmail());

        verify(usuarioRepository).save(original);
    }

    @Test
    void actualizarUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> usuarioService.actualizarUsuario(
                        999L, usuario()));

        assertEquals("Usuario no encontrado", error.getMessage());

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    @Test
    void eliminarUsuarioCorrectamente() {

        usuarioService.eliminarUsuario(1L);

        verify(usuarioRepository).deleteById(1L);
    }

    @Test
    void listarUsuariosCorrectamente() {

        Usuario existente = usuario();

        when(usuarioRepository.findAll())
                .thenReturn(List.of(existente));

        List<Usuario> resultado = usuarioService.listarUsuarios();

        assertEquals(1, resultado.size());
        assertSame(existente, resultado.get(0));
    }

    }
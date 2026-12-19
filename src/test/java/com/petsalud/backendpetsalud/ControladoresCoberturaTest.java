package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.controller.*;
import com.petsalud.backendpetsalud.dto.ProductoDTO;
import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.service.*;
import com.petsalud.backendpetsalud.security.Acceso;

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

    @Mock private ProductoService productoService;
    @Mock private RecompensaService recompensaService;
    @Mock private ExpedienteMedicoService expedienteMedicoService;
    @Mock private CitaService citaService;
    @Mock private UsuarioService usuarioService;
    @Mock private VentaService ventaService;

    @Mock private RecompensaRepository recompensaRepository;
    @Mock private ExpedienteMedicoRepository expedienteRepository;
    @Mock private CitaRepository citaRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private VentaRepository ventaRepository;

    @Mock private AuthenticationManager manager;
    @Mock private JwtEncoder encoder;

    @InjectMocks private ProductoController productoController;
    @InjectMocks private RecompensaController recompensaController;
    @InjectMocks private ExpedienteMedicoController expedienteController;
    @InjectMocks private CitaController citaController;
    @InjectMocks private UsuarioController usuarioController;
    @InjectMocks private VentaController ventaController;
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

    // ========================================
    // DATOS DE PRUEBA
    // ========================================

    private Usuario usuario() {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Cliente");
        u.setApellido("Prueba");
        u.setEmail("cliente@petsalud.cl");
        u.setRol(Rol.CLIENTE);
        return u;
    }

    private Producto producto() {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Alimento");
        p.setDescripcion("Alimento para mascotas");
        p.setPrecio(new BigDecimal("15000"));
        p.setStock(3);
        p.setCategoria("Alimentos");
        return p;
    }

    private Recompensa recompensa() {
        Recompensa r = new Recompensa();
        r.setId(1L);
        r.setUsuario(usuario());
        r.setDescripcion("Premio");
        r.setPuntos(100);
        r.setFecha(LocalDateTime.now());
        return r;
    }

    private ExpedienteMedico expediente() {
        ExpedienteMedico e = new ExpedienteMedico();
        e.setId(1L);
        return e;
    }

    private Cita cita() {
        Cita c = new Cita();
        c.setId(1L);
        return c;
    }

    private Venta venta() {
        return Venta.builder()
                .id(1L)
                .usuario(usuario())
                .productos(List.of(producto()))
                .total(new BigDecimal("15000"))
                .fecha(LocalDateTime.now())
                .build();
    }

    // ========================================
    // PRODUCTOS
    // ========================================

    @Test
    void agregarProducto201() {
        Producto p = producto();

        ProductoDTO dto = new ProductoDTO(
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getStock(),
                p.getCategoria()
        );

        Producto entrada = dto.convertirAEntidad();

        when(productoService.agregarProducto(entrada))
                .thenReturn(p);

        var respuesta =
                productoController.agregarProducto(dto);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertNotNull(respuesta.getBody());
        assertNotNull(respuesta.getHeaders().getLocation());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("actualizar"));
        assertTrue(respuesta.getBody().hasLink("eliminar"));
        assertTrue(respuesta.getBody().hasLink("productos"));

        verify(productoService).agregarProducto(entrada);
    }

    @Test
    void obtenerProducto200() {
        when(productoService.obtenerProductoPorId(1L))
                .thenReturn(Optional.of(producto()));

        var respuesta =
                productoController.obtenerProductoPorId(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertNotNull(respuesta.getBody());

        assertEquals("Alimento",
                respuesta.getBody().getContent().getNombre());
    }

    @Test
    void obtenerProducto404() {
        when(productoService.obtenerProductoPorId(999L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                productoController.obtenerProductoPorId(999L)
                        .getStatusCode());
    }

    @Test
    void actualizarProducto200() {
        Producto p = producto();

        ProductoDTO dto = new ProductoDTO(
                p.getNombre(),
                p.getDescripcion(),
                p.getPrecio(),
                p.getStock(),
                p.getCategoria()
        );

        Producto entrada = dto.convertirAEntidad();

        when(productoService.actualizarProducto(1L, entrada))
                .thenReturn(p);

        var respuesta =
                productoController.actualizarProducto(1L, dto);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertNotNull(respuesta.getBody());

        assertTrue(respuesta.getBody().hasLink("self"));

        verify(productoService)
                .actualizarProducto(1L, entrada);
    }

    @Test
    void eliminarProducto204() {
        assertEquals(HttpStatus.NO_CONTENT,
                productoController.eliminarProducto(1L)
                        .getStatusCode());

        verify(productoService).eliminarProducto(1L);
    }

    @Test
    void listarProductos200() {
        when(productoService.listarProductos())
                .thenReturn(List.of(producto()));

        var respuesta = productoController.listarProductos();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void listarProductosPorCategoria200() {
        when(productoService
                .listarProductosPorCategoria("Alimentos"))
                .thenReturn(List.of(producto()));

        var respuesta = productoController
                .listarProductosPorCategoria("Alimentos");

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertTrue(respuesta.getBody().hasLink("todos"));

        verify(productoService)
                .listarProductosPorCategoria("Alimentos");
    }

    @Test
    void listarProductosStockBajo200() {
        when(productoService.listarProductosConStockBajo(5))
                .thenReturn(List.of(producto()));

        var respuesta =
                productoController.listarProductosConStockBajo(5);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertTrue(respuesta.getBody().hasLink("todos"));

        verify(productoService)
                .listarProductosConStockBajo(5);
    }

    // ========================================
    // RECOMPENSAS
    // ========================================

    @Test
    void agregarRecompensa201() {
        Recompensa r = recompensa();

        when(recompensaService.agregarRecompensa(1L, r))
                .thenReturn(r);

        var respuesta =
                recompensaController.agregarRecompensa(1L, r);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("eliminar"));

        verify(acceso).usuarioId(1L);
    }

    @Test
    void obtenerRecompensa200() {
        Recompensa r = recompensa();

        when(recompensaRepository.findById(1L))
                .thenReturn(Optional.of(r));

        when(acceso.usuario(r.getUsuario()))
                .thenReturn(true);

        when(recompensaService.obtenerRecompensaPorId(1L))
                .thenReturn(Optional.of(r));

        var respuesta =
                recompensaController.obtenerRecompensaPorId(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(100,
                respuesta.getBody().getContent().getPuntos());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerRecompensa404Repositorio() {
        when(recompensaRepository.findById(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> recompensaController
                        .obtenerRecompensaPorId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(recompensaService);
    }

    @Test
    void obtenerRecompensa404Servicio() {
        Recompensa r = recompensa();

        when(recompensaRepository.findById(1L))
                .thenReturn(Optional.of(r));

        when(acceso.usuario(r.getUsuario()))
                .thenReturn(true);

        when(recompensaService.obtenerRecompensaPorId(1L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                recompensaController.obtenerRecompensaPorId(1L)
                        .getStatusCode());
    }

    @Test
    void listarRecompensas200() {
        when(recompensaService.listarRecompensasPorUsuario(1L))
                .thenReturn(List.of(recompensa()));

        var respuesta = recompensaController
                .listarRecompensasPorUsuario(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        verify(acceso).usuarioId(1L);
    }

    @Test
    void eliminarRecompensa204() {
        Recompensa r = recompensa();

        when(recompensaRepository.findById(1L))
                .thenReturn(Optional.of(r));

        when(acceso.usuario(r.getUsuario()))
                .thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT,
                recompensaController.eliminarRecompensa(1L)
                        .getStatusCode());

        verify(recompensaService).eliminarRecompensa(1L);
        verify(acceso).exigir(true);
    }

    // ========================================
    // EXPEDIENTES MEDICOS
    // ========================================

    @Test
    void agregarExpediente201() {
        ExpedienteMedico e = expediente();

        when(expedienteMedicoService.agregarRegistro(1L, 2L, e))
                .thenReturn(e);

        var respuesta =
                expedienteController.agregarRegistro(1L, 2L, e);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("eliminar"));

        verify(acceso).veterinarioId(2L);
    }

    @Test
    void obtenerExpediente200() {
        ExpedienteMedico e = expediente();

        when(expedienteMedicoService.obtenerRegistroPorId(1L))
                .thenReturn(Optional.of(e));

        when(acceso.expediente(e)).thenReturn(true);

        assertEquals(HttpStatus.OK,
                expedienteController.obtenerRegistroPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerExpediente404() {
        when(expedienteMedicoService.obtenerRegistroPorId(999L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                expedienteController.obtenerRegistroPorId(999L)
                        .getStatusCode());
    }

    @Test
    void listarExpedientesPorMascota200() {
        ExpedienteMedico permitido = expediente();
        ExpedienteMedico rechazado = expediente();

        rechazado.setId(2L);

        when(expedienteMedicoService.listarRegistrosPorMascota(1L))
                .thenReturn(List.of(permitido, rechazado));

        when(acceso.expediente(permitido)).thenReturn(true);
        when(acceso.expediente(rechazado)).thenReturn(false);

        var respuesta =
                expedienteController.listarRegistrosPorMascota(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertSame(permitido,
                respuesta.getBody().getContent()
                        .iterator().next().getContent());
    }

    @Test
    void listarTodosExpedientes200() {
        ExpedienteMedico e = expediente();

        when(expedienteRepository.findAll())
                .thenReturn(List.of(e));

        when(acceso.expediente(e)).thenReturn(true);

        var respuesta =
                expedienteController.listarExpedientes();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertTrue(respuesta.getBody().hasLink("self"));
    }

    @Test
    void eliminarExpediente204() {
        assertEquals(HttpStatus.NO_CONTENT,
                expedienteController.eliminarRegistro(1L)
                        .getStatusCode());

        verify(expedienteMedicoService).eliminarRegistro(1L);
    }

    // ========================================
    // CITAS
    // ========================================

    @Test
    void agendarCita201() {
        Cita c = cita();

        LocalDateTime fecha =
                LocalDateTime.now().plusDays(2);

        var solicitud = new CitaController.SolicitudCita(
                1L, 2L, fecha, "Control veterinario");

        when(citaService.agendarCita(
                1L, 2L, fecha, "Control veterinario"))
                .thenReturn(c);

        var respuesta =
                citaController.agendarCita(solicitud);

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("cancelar"));
        assertTrue(respuesta.getBody().hasLink("actualizar-estado"));

        verify(acceso).mascotaId(1L);
    }

    @Test
    void obtenerCita200() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        assertEquals(HttpStatus.OK,
                citaController.obtenerCitaPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerCita404() {
        when(citaService.obtenerCitaPorId(999L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                citaController.obtenerCitaPorId(999L)
                        .getStatusCode());
    }

    @Test
    void actualizarEstadoCita200() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        when(citaService.actualizarEstadoCita(1L, "CONFIRMADA"))
                .thenReturn(c);

        assertEquals(HttpStatus.OK,
                citaController.actualizarEstadoCita(
                        1L, "CONFIRMADA").getStatusCode());

        verify(acceso).exigir(true);

        verify(citaService)
                .actualizarEstadoCita(1L, "CONFIRMADA");
    }

    @Test
    void cancelarCita204() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT,
                citaController.cancelarCita(1L)
                        .getStatusCode());

        verify(citaService).cancelarCita(1L);
    }

    @Test
    void cancelarCitaInexistente404() {
        when(citaService.obtenerCitaPorId(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> citaController.cancelarCita(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verify(citaService, never()).cancelarCita(anyLong());
    }

    @Test
    void listarCitasPorMascota200() {
        Cita c = cita();

        when(citaService.listarCitasPorMascota(1L))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasPorMascota(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarCitasPorVeterinario200() {
        Cita c = cita();

        when(citaService.listarCitasPorVeterinario(2L))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasPorVeterinario(2L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarCitasEntreFechas200() {
        Cita c = cita();

        String inicio = "2027-01-01T00:00:00";
        String fin = "2027-01-31T23:59:59";

        when(citaService.listarCitasEntreFechas(
                LocalDateTime.parse(inicio),
                LocalDateTime.parse(fin)))
                .thenReturn(List.of(c));

        when(acceso.cita(c)).thenReturn(true);

        var respuesta =
                citaController.listarCitasEntreFechas(inicio, fin);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    @Test
    void listarTodasCitas200() {
        Cita permitida = cita();
        Cita rechazada = cita();

        rechazada.setId(2L);

        when(citaRepository.findAll())
                .thenReturn(List.of(permitida, rechazada));

        when(acceso.cita(permitida)).thenReturn(true);
        when(acceso.cita(rechazada)).thenReturn(false);

        var respuesta = citaController.listarCitas();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        assertSame(permitida,
                respuesta.getBody().getContent()
                        .iterator().next().getContent());
    }

    // ========================================
    // USUARIOS
    // ========================================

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

    // ========================================
    // VENTAS
    // ========================================

    @Test
    void realizarVenta201() {
        Venta v = venta();

        when(ventaService.realizarVenta(1L, List.of(1L)))
                .thenReturn(v);

        var respuesta =
                ventaController.realizarVenta(1L, List.of(1L));

        assertEquals(HttpStatus.CREATED,
                respuesta.getStatusCode());

        assertTrue(respuesta.getBody().hasLink("self"));
        assertTrue(respuesta.getBody().hasLink("ventas"));

        verify(acceso).usuarioId(1L);
    }

    @Test
    void obtenerVenta200() {
        Venta v = venta();

        when(ventaRepository.findById(1L))
                .thenReturn(Optional.of(v));

        when(acceso.usuario(v.getUsuario()))
                .thenReturn(true);

        when(ventaService.obtenerVentaPorId(1L))
                .thenReturn(Optional.of(v));

        assertEquals(HttpStatus.OK,
                ventaController.obtenerVentaPorId(1L)
                        .getStatusCode());

        verify(acceso).exigir(true);
    }

    @Test
    void obtenerVenta404Repositorio() {
        when(ventaRepository.findById(999L))
                .thenReturn(Optional.empty());

        var error = assertThrows(
                ResponseStatusException.class,
                () -> ventaController.obtenerVentaPorId(999L));

        assertEquals(HttpStatus.NOT_FOUND,
                error.getStatusCode());

        verifyNoInteractions(ventaService);
    }

    @Test
    void obtenerVenta404Servicio() {
        Venta v = venta();

        when(ventaRepository.findById(1L))
                .thenReturn(Optional.of(v));

        when(acceso.usuario(v.getUsuario()))
                .thenReturn(true);

        when(ventaService.obtenerVentaPorId(1L))
                .thenReturn(Optional.empty());

        assertEquals(HttpStatus.NOT_FOUND,
                ventaController.obtenerVentaPorId(1L)
                        .getStatusCode());
    }

    @Test
    void listarVentasPorUsuario200() {
        when(ventaService.listarVentasPorUsuario(1L))
                .thenReturn(List.of(venta()));

        var respuesta =
                ventaController.listarVentasPorUsuario(1L);

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());

        verify(acceso).usuarioId(1L);
    }

    @Test
    void listarTodasVentas200() {
        when(ventaService.listarTodasLasVentas())
                .thenReturn(List.of(venta()));

        var respuesta =
                ventaController.listarTodasLasVentas();

        assertEquals(HttpStatus.OK,
                respuesta.getStatusCode());

        assertEquals(1,
                respuesta.getBody().getContent().size());
    }

    // ========================================
    // AUTENTICACION JWT
    // ========================================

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

    // ========================================
    // VALIDACIONES DE ACCESO SIMULADAS
    // ========================================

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

    @Test
    void rechazarAccesoCita403() {
        Cita c = cita();

        when(citaService.obtenerCitaPorId(1L))
                .thenReturn(Optional.of(c));

        when(acceso.cita(c)).thenReturn(false);

        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN))
                .when(acceso).exigir(false);

        var error = assertThrows(
                ResponseStatusException.class,
                () -> citaController.cancelarCita(1L));

        assertEquals(HttpStatus.FORBIDDEN,
                error.getStatusCode());

        verify(citaService, never()).cancelarCita(anyLong());
    }
}
package com.petsalud.backendpetsalud;

import com.petsalud.backendpetsalud.entity.*;
import com.petsalud.backendpetsalud.repository.*;
import com.petsalud.backendpetsalud.service.*;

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
    private ProductoRepository productoRepository;

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private RecompensaRepository recompensaRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @InjectMocks
    private VentaServiceImpl ventaService;

    @InjectMocks
    private RecompensaServiceImpl recompensaService;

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

    private Producto producto() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Alimento");
        producto.setDescripcion("Alimento para mascotas");
        producto.setPrecio(new BigDecimal("15000"));
        producto.setStock(10);
        producto.setCategoria("Alimentos");
        return producto;
    }

    private Recompensa recompensa() {
        Recompensa recompensa = new Recompensa();
        recompensa.setId(1L);
        recompensa.setDescripcion("Premio por compra");
        recompensa.setPuntos(100);
        return recompensa;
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

    // ========================================
    // PRUEBAS DEL SERVICIO DE PRODUCTOS
    // ========================================

    @Test
    void agregarProductoCorrectamente() {

        Producto nuevo = producto();

        when(productoRepository.findByNombre(nuevo.getNombre()))
                .thenReturn(Optional.empty());

        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Producto resultado =
                productoService.agregarProducto(nuevo);

        assertSame(nuevo, resultado);
        assertEquals("Alimento", resultado.getNombre());
        assertEquals(10, resultado.getStock());

        verify(productoRepository).save(nuevo);
    }

    @Test
    void rechazarProductoDuplicado() {

        Producto nuevo = producto();

        when(productoRepository.findByNombre(nuevo.getNombre()))
                .thenReturn(Optional.of(producto()));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> productoService.agregarProducto(nuevo));

        assertEquals("El producto ya existe", error.getMessage());

        verify(productoRepository, never())
                .save(any(Producto.class));
    }

    @Test
    void obtenerProductoExistente() {

        Producto existente = producto();

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        assertSame(existente,
                productoService.obtenerProductoPorId(1L)
                        .orElseThrow());
    }

    @Test
    void obtenerProductoInexistente() {

        when(productoRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertTrue(productoService
                .obtenerProductoPorId(999L).isEmpty());
    }

    @Test
    void actualizarProductoCorrectamente() {

        Producto original = producto();
        Producto nuevosDatos = producto();

        nuevosDatos.setNombre("Alimento premium");
        nuevosDatos.setDescripcion("Nueva descripcion");
        nuevosDatos.setPrecio(new BigDecimal("20000"));
        nuevosDatos.setStock(25);
        nuevosDatos.setCategoria("Premium");

        when(productoRepository.findById(1L))
                .thenReturn(Optional.of(original));

        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Producto resultado =
                productoService.actualizarProducto(1L, nuevosDatos);

        assertEquals("Alimento premium", resultado.getNombre());
        assertEquals("Nueva descripcion", resultado.getDescripcion());
        assertEquals(new BigDecimal("20000"), resultado.getPrecio());
        assertEquals(25, resultado.getStock());
        assertEquals("Premium", resultado.getCategoria());
        assertEquals(1L, resultado.getId());

        verify(productoRepository).save(original);
    }

    @Test
    void actualizarProductoInexistente() {

        when(productoRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> productoService.actualizarProducto(
                        999L, producto()));

        assertEquals("Producto no encontrado", error.getMessage());

        verify(productoRepository, never())
                .save(any(Producto.class));
    }

    @Test
    void eliminarProductoCorrectamente() {

        productoService.eliminarProducto(1L);

        verify(productoRepository).deleteById(1L);
    }

    @Test
    void listarProductosCorrectamente() {

        Producto existente = producto();

        when(productoRepository.findAll())
                .thenReturn(List.of(existente));

        List<Producto> resultado =
                productoService.listarProductos();

        assertEquals(1, resultado.size());
        assertSame(existente, resultado.get(0));
    }

    @Test
    void listarProductosPorCategoria() {

        Producto existente = producto();

        when(productoRepository.findByCategoria("Alimentos"))
                .thenReturn(List.of(existente));

        List<Producto> resultado =
                productoService.listarProductosPorCategoria(
                        "Alimentos");

        assertEquals(1, resultado.size());
        assertEquals("Alimentos", resultado.get(0).getCategoria());

        verify(productoRepository).findByCategoria("Alimentos");
    }

    @Test
    void listarProductosConStockBajo() {

        Producto existente = producto();
        existente.setStock(2);

        when(productoRepository.findByStockLessThan(5))
                .thenReturn(List.of(existente));

        List<Producto> resultado =
                productoService.listarProductosConStockBajo(5);

        assertEquals(1, resultado.size());
        assertTrue(resultado.get(0).getStock() < 5);

        verify(productoRepository).findByStockLessThan(5);
    }

    // ========================================
    // PRUEBAS DEL SERVICIO DE VENTAS
    // ========================================

    @Test
    void realizarVentaCorrectamente() {

        Usuario comprador = usuario();
        Producto vendido = producto();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(comprador));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(vendido));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Venta resultado =
                ventaService.realizarVenta(1L, List.of(1L));

        assertNotNull(resultado);
        assertSame(comprador, resultado.getUsuario());
        assertEquals(new BigDecimal("15000"), resultado.getTotal());
        assertEquals(9, vendido.getStock());
        assertNotNull(resultado.getFecha());
        assertEquals(1, resultado.getProductos().size());

        verify(productoRepository).save(vendido);
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void realizarVentaConVariosProductos() {

        Producto primero = producto();

        Producto segundo = producto();
        segundo.setId(2L);
        segundo.setNombre("Juguete");
        segundo.setPrecio(new BigDecimal("5000"));
        segundo.setStock(3);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario()));

        when(productoRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(List.of(primero, segundo));

        when(ventaRepository.save(any(Venta.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Venta resultado =
                ventaService.realizarVenta(1L, List.of(1L, 2L));

        assertEquals(new BigDecimal("20000"), resultado.getTotal());
        assertEquals(2, resultado.getProductos().size());
        assertEquals(9, primero.getStock());
        assertEquals(2, segundo.getStock());

        verify(productoRepository).save(primero);
        verify(productoRepository).save(segundo);
        verify(ventaRepository).save(any(Venta.class));
    }

    @Test
    void rechazarVentaConProductosNulos() {

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, null));

        assertEquals("Productos obligatorios", error.getMessage());

        verifyNoInteractions(usuarioRepository);
        verifyNoInteractions(productoRepository);
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void rechazarVentaSinProductos() {

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of()));

        assertEquals("Productos obligatorios", error.getMessage());

        verifyNoInteractions(ventaRepository);
    }

    @Test
    void rechazarVentaUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(
                        999L, List.of(1L)));

        assertEquals("Usuario no encontrado", error.getMessage());

        verifyNoInteractions(productoRepository);
        verifyNoInteractions(ventaRepository);
    }

    @Test
    void rechazarVentaProductoInexistente() {

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario()));

        when(productoRepository.findAllById(List.of(999L)))
                .thenReturn(List.of());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(
                        1L, List.of(999L)));

        assertEquals("Algunos productos no fueron encontrados",
                error.getMessage());

        verify(ventaRepository, never())
                .save(any(Venta.class));
    }

    @Test
    void rechazarVentaSinStock() {

        Producto agotado = producto();
        agotado.setStock(0);

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(usuario()));

        when(productoRepository.findAllById(List.of(1L)))
                .thenReturn(List.of(agotado));

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> ventaService.realizarVenta(1L, List.of(1L)));

        assertEquals(
                "El producto Alimento no tiene stock disponible",
                error.getMessage());

        assertEquals(0, agotado.getStock());

        verify(productoRepository, never())
                .save(any(Producto.class));

        verify(ventaRepository, never())
                .save(any(Venta.class));
    }

    @Test
    void obtenerVentaExistente() {

        Venta existente = venta();

        when(ventaRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        assertSame(existente,
                ventaService.obtenerVentaPorId(1L)
                        .orElseThrow());
    }

    @Test
    void listarVentasPorUsuario() {

        Venta existente = venta();

        when(ventaRepository.findByUsuarioId(1L))
                .thenReturn(List.of(existente));

        List<Venta> resultado =
                ventaService.listarVentasPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertSame(existente, resultado.get(0));

        verify(ventaRepository).findByUsuarioId(1L);
    }

    @Test
    void listarTodasLasVentas() {

        Venta existente = venta();

        when(ventaRepository.findAll())
                .thenReturn(List.of(existente));

        List<Venta> resultado =
                ventaService.listarTodasLasVentas();

        assertEquals(1, resultado.size());
        assertSame(existente, resultado.get(0));
    }

    // ========================================
    // PRUEBAS DEL SERVICIO DE RECOMPENSAS
    // ========================================

    @Test
    void agregarRecompensaCorrectamente() {

        Usuario beneficiario = usuario();
        Recompensa nueva = recompensa();

        when(usuarioRepository.findById(1L))
                .thenReturn(Optional.of(beneficiario));

        when(recompensaRepository.save(any(Recompensa.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Recompensa resultado =
                recompensaService.agregarRecompensa(1L, nueva);

        assertNotNull(resultado);
        assertSame(beneficiario, resultado.getUsuario());
        assertNotNull(resultado.getFecha());
        assertEquals(100, resultado.getPuntos());
        assertEquals("Premio por compra", resultado.getDescripcion());

        verify(recompensaRepository).save(nueva);
    }

    @Test
    void rechazarRecompensaUsuarioInexistente() {

        when(usuarioRepository.findById(999L))
                .thenReturn(Optional.empty());

        IllegalArgumentException error = assertThrows(
                IllegalArgumentException.class,
                () -> recompensaService.agregarRecompensa(
                        999L, recompensa()));

        assertEquals("Usuario no encontrado", error.getMessage());

        verify(recompensaRepository, never())
                .save(any(Recompensa.class));
    }

    @Test
    void obtenerRecompensaExistente() {

        Recompensa existente = recompensa();

        when(recompensaRepository.findById(1L))
                .thenReturn(Optional.of(existente));

        assertSame(existente,
                recompensaService.obtenerRecompensaPorId(1L)
                        .orElseThrow());
    }

    @Test
    void listarRecompensasPorUsuario() {

        Recompensa existente = recompensa();

        when(recompensaRepository.findByUsuarioId(1L))
                .thenReturn(List.of(existente));

        List<Recompensa> resultado =
                recompensaService.listarRecompensasPorUsuario(1L);

        assertEquals(1, resultado.size());
        assertEquals(100, resultado.get(0).getPuntos());

        verify(recompensaRepository).findByUsuarioId(1L);
    }

    @Test
    void eliminarRecompensaCorrectamente() {

        recompensaService.eliminarRecompensa(1L);

        verify(recompensaRepository).deleteById(1L);
    }
}

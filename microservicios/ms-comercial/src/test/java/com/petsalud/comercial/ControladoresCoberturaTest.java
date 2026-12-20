package com.petsalud.comercial;

import com.petsalud.comercial.controller.*;
import com.petsalud.comercial.dto.ProductoDTO;
import com.petsalud.comercial.entity.*;
import com.petsalud.comercial.repository.*;
import com.petsalud.comercial.service.*;
import com.petsalud.comercial.security.Acceso;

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
    @Mock private VentaService ventaService;
    @Mock private RecompensaRepository recompensaRepository;
    @Mock private VentaRepository ventaRepository;
    @InjectMocks private ProductoController productoController;
    @InjectMocks private RecompensaController recompensaController;
    @InjectMocks private VentaController ventaController;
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
        r.setUsuarioId(1L);
        r.setDescripcion("Premio");
        r.setPuntos(100);
        r.setFecha(LocalDateTime.now());
        return r;
    }
    private Venta venta() {
        return Venta.builder()
                .id(1L)
                .usuarioId(1L)
                .productos(List.of(producto()))
                .total(new BigDecimal("15000"))
                .fecha(LocalDateTime.now())
                .build();
    }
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

        when(acceso.usuario(r.getUsuarioId()))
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

        when(acceso.usuario(r.getUsuarioId()))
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

        when(acceso.usuario(r.getUsuarioId()))
                .thenReturn(true);

        assertEquals(HttpStatus.NO_CONTENT,
                recompensaController.eliminarRecompensa(1L)
                        .getStatusCode());

        verify(recompensaService).eliminarRecompensa(1L);
        verify(acceso).exigir(true);
    }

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

        when(acceso.usuario(v.getUsuarioId()))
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

        when(acceso.usuario(v.getUsuarioId()))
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

}

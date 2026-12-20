package com.petsalud.comercial;

import com.petsalud.comercial.entity.Producto;
import com.petsalud.comercial.repository.ProductoRepository;
import com.petsalud.comercial.service.ProductoServiceImpl;
import com.petsalud.comercial.service.VentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MicroservicioTest {

    @Test
    void rechazarVentaSinProductos() {
        var servicio = new VentaServiceImpl();
        assertThrows(IllegalArgumentException.class,
            () -> servicio.realizarVenta(1L, List.of()));
    }

    @Test
    void rechazarProductoDuplicado() {
        var repo = mock(ProductoRepository.class);
        var servicio = new ProductoServiceImpl();
        ReflectionTestUtils.setField(servicio,
            "productoRepository", repo);

        var producto = new Producto();
        producto.setNombre("Alimento");

        when(repo.findByNombre("Alimento"))
            .thenReturn(Optional.of(producto));

        assertThrows(IllegalArgumentException.class,
            () -> servicio.agregarProducto(producto));
    }

    @Test
    void agregarProducto() {
        var repo = mock(ProductoRepository.class);
        var servicio = new ProductoServiceImpl();
        ReflectionTestUtils.setField(servicio,
            "productoRepository", repo);

        var producto = new Producto();
        producto.setNombre("Alimento");

        when(repo.findByNombre("Alimento"))
            .thenReturn(Optional.empty());
        when(repo.save(producto)).thenReturn(producto);

        assertEquals(producto,
            servicio.agregarProducto(producto));
        verify(repo).save(producto);
    }
}

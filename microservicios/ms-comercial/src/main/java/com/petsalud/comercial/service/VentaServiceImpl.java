package com.petsalud.comercial.service;

import com.petsalud.comercial.entity.Producto;
import com.petsalud.comercial.entity.Usuario;
import com.petsalud.comercial.entity.Venta;
import com.petsalud.comercial.repository.ProductoRepository;
import com.petsalud.comercial.repository.UsuarioRepository;
import com.petsalud.comercial.repository.VentaRepository;
import com.petsalud.comercial.service.VentaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Venta realizarVenta(Long usuarioId, List<Long> productosIds) {
        if(productosIds==null || productosIds.isEmpty()) throw new IllegalArgumentException("Productos obligatorios");
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));

        List<Producto> productos = productoRepository.findAllById(productosIds);

        if (productos.size() != productosIds.size()) {
            throw new IllegalArgumentException("Algunos productos no fueron encontrados");
        }

        BigDecimal total = BigDecimal.ZERO;
        for (Producto producto : productos) {
            if (producto.getStock() <= 0) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no tiene stock disponible");
            }
            // Restar stock
            producto.setStock(producto.getStock() - 1);
            productoRepository.save(producto);

            total = total.add(producto.getPrecio());
        }

        Venta venta = Venta.builder()
                .usuarioId(usuario.getId())
                .productos(productos)
                .total(total)
                .fecha(LocalDateTime.now())
                .build();

        return ventaRepository.save(venta);
    }

    @Override
    public Optional<Venta> obtenerVentaPorId(Long id) {
        return ventaRepository.findById(id);
    }

    @Override
    public List<Venta> listarVentasPorUsuario(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Venta> listarTodasLasVentas() {
        return ventaRepository.findAll();
    }
}


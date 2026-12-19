package com.petsalud.backendpetsalud.dto;

import com.petsalud.backendpetsalud.entity.Producto;
import java.math.BigDecimal;

public record ProductoDTO(
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        String categoria
) {

    public Producto convertirAEntidad() {

        return Producto.builder()
                .nombre(nombre)
                .descripcion(descripcion)
                .precio(precio)
                .stock(stock)
                .categoria(categoria)
                .build();
    }
}
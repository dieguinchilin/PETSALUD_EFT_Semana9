package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.dto.ProductoDTO;
import com.petsalud.backendpetsalud.entity.Producto;
import com.petsalud.backendpetsalud.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.CollectionModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/productos")
@Tag(
    name = "Productos",
    description = "Gestion de productos e inventario de PETSALUD"
)
public class ProductoController {

    @Autowired
    private ProductoService productoService;

    @Operation(
        summary = "Agregar producto",
        description = "Registra un nuevo producto en el inventario"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Producto registrado correctamente"
    )
    @PostMapping
    public ResponseEntity<EntityModel<Producto>> agregarProducto(
            @RequestBody ProductoDTO productoDTO) {

        Producto nuevoProducto =
                productoService.agregarProducto(
                        productoDTO.convertirAEntidad());

        var modelo = crearModelo(nuevoProducto);

        return ResponseEntity.created(
                modelo.getRequiredLink("self").toUri()
        ).body(modelo);
    }

    @Operation(
        summary = "Consultar producto por ID",
        description = "Obtiene los datos de un producto registrado"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Producto encontrado"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Producto no encontrado"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> obtenerProductoPorId(
            @Parameter(description = "ID del producto")
            @PathVariable Long id) {

        return productoService.obtenerProductoPorId(id)
                .map(producto ->
                        ResponseEntity.ok(crearModelo(producto)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Actualizar producto",
        description = "Modifica los datos de un producto existente"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Producto actualizado correctamente"
    )
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Producto>> actualizarProducto(
            @PathVariable Long id,
            @RequestBody ProductoDTO productoDTO) {

        Producto productoActualizado =
                productoService.actualizarProducto(
                        id,
                        productoDTO.convertirAEntidad());

        return ResponseEntity.ok(
                crearModelo(productoActualizado));
    }

    @Operation(
        summary = "Eliminar producto",
        description = "Elimina un producto del inventario"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Producto eliminado correctamente"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(
            @PathVariable Long id) {

        productoService.eliminarProducto(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Listar productos",
        description = "Obtiene todos los productos del inventario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductos() {

        List<EntityModel<Producto>> productos =
                productoService.listarProductos()
                        .stream()
                        .map(this::crearModelo)
                        .toList();

        return ResponseEntity.ok(
                CollectionModel.of(
                        productos,
                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Listar productos por categoria",
        description = "Filtra los productos segun su categoria"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/categoria")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosPorCategoria(
            @Parameter(
                description = "Categoria del producto",
                example = "Alimentos"
            )
            @RequestParam String categoria) {

        List<EntityModel<Producto>> productos =
                productoService.listarProductosPorCategoria(categoria)
                        .stream()
                        .map(this::crearModelo)
                        .toList();

        return ResponseEntity.ok(
                CollectionModel.of(
                        productos,

                        linkTo(methodOn(ProductoController.class)
                                .listarProductosPorCategoria(categoria))
                                .withSelfRel(),

                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withRel("todos")
                )
        );
    }

    @Operation(
        summary = "Consultar productos con stock bajo",
        description = "Obtiene productos con existencias reducidas"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/stock-bajo")
    public ResponseEntity<CollectionModel<EntityModel<Producto>>> listarProductosConStockBajo(
            @Parameter(
                description = "Cantidad de referencia",
                example = "5"
            )
            @RequestParam Integer cantidad) {

        List<EntityModel<Producto>> productos =
                productoService.listarProductosConStockBajo(cantidad)
                        .stream()
                        .map(this::crearModelo)
                        .toList();

        return ResponseEntity.ok(
                CollectionModel.of(
                        productos,

                        linkTo(methodOn(ProductoController.class)
                                .listarProductosConStockBajo(cantidad))
                                .withSelfRel(),

                        linkTo(methodOn(ProductoController.class)
                                .listarProductos())
                                .withRel("todos")
                )
        );
    }

    // Generacion de enlaces HATEOAS
    private EntityModel<Producto> crearModelo(Producto producto) {

        return EntityModel.of(
                producto,

                linkTo(methodOn(ProductoController.class)
                        .obtenerProductoPorId(producto.getId()))
                        .withSelfRel(),

                linkTo(methodOn(ProductoController.class)
                        .actualizarProducto(producto.getId(), null))
                        .withRel("actualizar"),

                linkTo(methodOn(ProductoController.class)
                        .eliminarProducto(producto.getId()))
                        .withRel("eliminar"),

                linkTo(methodOn(ProductoController.class)
                        .listarProductos())
                        .withRel("productos")
        );
    }
}
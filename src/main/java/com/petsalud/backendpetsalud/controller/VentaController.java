
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Venta;
import com.petsalud.backendpetsalud.service.VentaService;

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
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="bearerAuth")
@RestController
@RequestMapping("/api/ventas")
@Tag(
    name = "Ventas",
    description = "Gestion de ventas y transacciones de PETSALUD"
)
public class VentaController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;
    @Autowired private com.petsalud.backendpetsalud.repository.VentaRepository accesoRepo;
    private void verificarId(Long id){var recurso=accesoRepo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND)); acceso.exigir(acceso.usuario(recurso.getUsuario()));}

    @Autowired
    private VentaService ventaService;

    @Operation(
        summary = "Realizar venta",
        description = "Registra una venta de productos asociada a un usuario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Venta registrada correctamente"
    )
    @PostMapping
    public ResponseEntity<EntityModel<Venta>> realizarVenta(
            @Parameter(description = "ID del usuario")
            @RequestParam Long usuarioId,

            @RequestBody List<Long> productosIds) { 
        acceso.usuarioId(usuarioId);

        Venta nuevaVenta =
                ventaService.realizarVenta(
                        usuarioId,
                        productosIds
                );

        var modelo = crearModelo(nuevaVenta);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar venta por ID",
        description = "Obtiene los datos de una venta registrada"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Venta encontrada"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Venta no encontrada"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Venta>> obtenerVentaPorId(
            @Parameter(description = "ID de la venta")
            @PathVariable Long id) {
        verificarId(id);

        return ventaService.obtenerVentaPorId(id)
                .map(venta ->
                        ResponseEntity.ok(crearModelo(venta)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Listar ventas por usuario",
        description = "Obtiene las ventas asociadas a un usuario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarVentasPorUsuario(
            @Parameter(description = "ID del usuario")
            @PathVariable Long usuarioId) { 
        acceso.usuarioId(usuarioId);

        List<EntityModel<Venta>> ventas =
                ventaService.listarVentasPorUsuario(usuarioId)
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        ventas,
                        linkTo(methodOn(VentaController.class)
                                .listarVentasPorUsuario(usuarioId))
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Listar todas las ventas",
        description = "Obtiene todas las ventas registradas en PETSALUD"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Venta>>> listarTodasLasVentas() {

        List<EntityModel<Venta>> ventas =
                ventaService.listarTodasLasVentas()
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        ventas,
                        linkTo(methodOn(VentaController.class)
                                .listarTodasLasVentas())
                                .withSelfRel()
                )
        );
    }

    // Generacion de enlaces HATEOAS
    private EntityModel<Venta> crearModelo(Venta venta) {

        return EntityModel.of(
                venta,

                linkTo(methodOn(VentaController.class)
                        .obtenerVentaPorId(venta.getId()))
                        .withSelfRel(),

                linkTo(methodOn(VentaController.class)
                        .listarTodasLasVentas())
                        .withRel("ventas")
        );
    }
}

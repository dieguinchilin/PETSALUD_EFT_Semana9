
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Recompensa;
import com.petsalud.backendpetsalud.service.RecompensaService;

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
@RequestMapping("/api/recompensas")
@Tag(
    name = "Recompensas",
    description = "Gestion de puntos y recompensas de PETSALUD"
)
public class RecompensaController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;
    @Autowired private com.petsalud.backendpetsalud.repository.RecompensaRepository accesoRepo;
    private void verificarId(Long id){var recurso=accesoRepo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND)); acceso.exigir(acceso.usuario(recurso.getUsuario()));}

    @Autowired
    private RecompensaService recompensaService;

    @Operation(
        summary = "Agregar recompensa",
        description = "Asigna una recompensa a un usuario registrado"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Recompensa registrada correctamente"
    )
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Recompensa>> agregarRecompensa(
            @Parameter(description = "ID del usuario")
            @PathVariable Long usuarioId,
            @RequestBody Recompensa recompensa) { 
        acceso.usuarioId(usuarioId);

        Recompensa nuevaRecompensa =
                recompensaService.agregarRecompensa(
                        usuarioId,
                        recompensa
                );

        var modelo = crearModelo(nuevaRecompensa);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar recompensa por ID",
        description = "Obtiene los datos de una recompensa registrada"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Recompensa encontrada"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Recompensa no encontrada"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Recompensa>> obtenerRecompensaPorId(
            @Parameter(description = "ID de la recompensa")
            @PathVariable Long id) {
        verificarId(id);

        return recompensaService.obtenerRecompensaPorId(id)
                .map(recompensa ->
                        ResponseEntity.ok(crearModelo(recompensa)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Listar recompensas por usuario",
        description = "Obtiene todas las recompensas asociadas a un usuario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Recompensa>>> listarRecompensasPorUsuario(
            @Parameter(description = "ID del usuario")
            @PathVariable Long usuarioId) { 
        acceso.usuarioId(usuarioId);

        List<EntityModel<Recompensa>> recompensas =
                recompensaService.listarRecompensasPorUsuario(usuarioId)
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        recompensas,
                        linkTo(methodOn(RecompensaController.class)
                                .listarRecompensasPorUsuario(usuarioId))
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Eliminar recompensa",
        description = "Elimina una recompensa registrada"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Recompensa eliminada correctamente"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecompensa(
            @Parameter(description = "ID de la recompensa")
            @PathVariable Long id) {
        verificarId(id);

        recompensaService.eliminarRecompensa(id);

        return ResponseEntity.noContent().build();
    }

    // Generacion de enlaces HATEOAS
    private EntityModel<Recompensa> crearModelo(
            Recompensa recompensa) {

        return EntityModel.of(
                recompensa,

                linkTo(methodOn(RecompensaController.class)
                        .obtenerRecompensaPorId(recompensa.getId()))
                        .withSelfRel(),

                linkTo(methodOn(RecompensaController.class)
                        .eliminarRecompensa(recompensa.getId()))
                        .withRel("eliminar")
        );
    }
}
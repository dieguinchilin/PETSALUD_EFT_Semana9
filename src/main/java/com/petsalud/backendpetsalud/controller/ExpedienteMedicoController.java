
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.ExpedienteMedico;
import com.petsalud.backendpetsalud.service.ExpedienteMedicoService;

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
@RequestMapping("/api/expedientes")
@Tag(
    name = "Expedientes medicos",
    description = "Gestion de expedientes medicos de PETSALUD"
)
public class ExpedienteMedicoController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;

    @Autowired
    private ExpedienteMedicoService expedienteMedicoService;

    @Operation(
        summary = "Agregar registro medico",
        description = "Registra una nueva atencion veterinaria para una mascota"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Registro creado correctamente"
    )
    @PostMapping
    public ResponseEntity<EntityModel<ExpedienteMedico>> agregarRegistro(
            @Parameter(description = "ID de la mascota")
            @RequestParam Long mascotaId,

            @Parameter(description = "ID del veterinario")
            @RequestParam Long veterinarioId,

            @RequestBody ExpedienteMedico registro) {

        acceso.veterinarioId(veterinarioId);
        ExpedienteMedico nuevoRegistro =
                expedienteMedicoService.agregarRegistro(
                        mascotaId,
                        veterinarioId,
                        registro
                );

        var modelo = crearModelo(nuevoRegistro);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar expediente por ID",
        description = "Obtiene un registro medico especifico"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Registro encontrado"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Registro no encontrado"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<ExpedienteMedico>> obtenerRegistroPorId(
            @Parameter(description = "ID del expediente")
            @PathVariable Long id) {

        return expedienteMedicoService.obtenerRegistroPorId(id)
                .map(registro -> {acceso.exigir(acceso.expediente(registro));return ResponseEntity.ok(crearModelo(registro));})
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Listar expedientes por mascota",
        description = "Obtiene el historial medico de una mascota"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Historial medico obtenido"
    )
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarRegistrosPorMascota(
            @Parameter(description = "ID de la mascota")
            @PathVariable Long mascotaId) {

        List<EntityModel<ExpedienteMedico>> registros =
                expedienteMedicoService.listarRegistrosPorMascota(mascotaId)
                        .stream()
                        .filter(acceso::expediente)
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        registros,
                        linkTo(methodOn(ExpedienteMedicoController.class)
                                .listarRegistrosPorMascota(mascotaId))
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Eliminar registro medico",
        description = "Elimina un expediente medico registrado"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Registro eliminado correctamente"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRegistro(
            @PathVariable Long id) {

        expedienteMedicoService.eliminarRegistro(id);

        return ResponseEntity.noContent().build();
    }

    @Autowired private com.petsalud.backendpetsalud.repository.ExpedienteMedicoRepository expedientesRepo;
    @GetMapping public ResponseEntity<CollectionModel<EntityModel<ExpedienteMedico>>> listarExpedientes(){return ResponseEntity.ok(CollectionModel.of(expedientesRepo.findAll().stream().filter(acceso::expediente).map(this::crearModelo).toList(),linkTo(ExpedienteMedicoController.class).withSelfRel()));}
    // Generacion de enlaces HATEOAS
    private EntityModel<ExpedienteMedico> crearModelo(
            ExpedienteMedico registro) {

        return EntityModel.of(
                registro,

                linkTo(methodOn(ExpedienteMedicoController.class)
                        .obtenerRegistroPorId(registro.getId()))
                        .withSelfRel(),

                linkTo(methodOn(ExpedienteMedicoController.class)
                        .eliminarRegistro(registro.getId()))
                        .withRel("eliminar")
        );
    }
}
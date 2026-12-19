package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Mascota;
import com.petsalud.backendpetsalud.service.MascotaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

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
@RequestMapping("/api/mascotas")
@Tag(
    name = "Mascotas",
    description = "API para la gestion de mascotas de la clinica PETSALUD"
)
public class MascotaController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;
    @Autowired private com.petsalud.backendpetsalud.repository.MascotaRepository accesoRepo;
    private void verificarId(Long id){var recurso=accesoRepo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND)); acceso.exigir(acceso.mascota(recurso));}

    @Autowired
    private MascotaService mascotaService;

    @Operation(
        summary = "Registrar mascota",
        description = "Registra una nueva mascota asociada a un propietario"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Mascota registrada correctamente"),
        @ApiResponse(responseCode = "400", description = "Solicitud incorrecta"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @PostMapping("/propietario/{propietarioId}")
    public ResponseEntity<EntityModel<Mascota>> registrarMascota(
            @PathVariable Long propietarioId,
            @RequestBody Mascota mascota) { 
        acceso.usuarioId(propietarioId);

        Mascota nuevaMascota =
                mascotaService.registrarMascota(mascota, propietarioId);

        var modelo=agregarEnlaces(nuevaMascota, propietarioId);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar mascota por ID",
        description = "Obtiene la informacion de una mascota mediante su identificador"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Mascota encontrada"),
        @ApiResponse(responseCode = "404", description = "Mascota no encontrada"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> obtenerMascotaPorId(
            @PathVariable Long id) {
        verificarId(id);

        return mascotaService.obtenerMascotaPorId(id)
                .map(mascota -> ResponseEntity.ok(
                        agregarEnlaces(mascota, null)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Actualizar mascota",
        description = "Modifica la informacion de una mascota registrada"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Mascota actualizada"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Mascota>> actualizarMascota(
            @PathVariable Long id,
            @RequestBody Mascota mascota) {
        verificarId(id);

        Mascota mascotaActualizada =
                mascotaService.actualizarMascota(id, mascota);

        return ResponseEntity.ok(
                agregarEnlaces(mascotaActualizada, null)
        );
    }

    @Operation(
        summary = "Eliminar mascota",
        description = "Elimina una mascota mediante su identificador"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Mascota eliminada"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarMascota(
            @PathVariable Long id) {
        verificarId(id);

        mascotaService.eliminarMascota(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Listar mascotas por propietario",
        description = "Obtiene todas las mascotas asociadas a un propietario"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente"),
        @ApiResponse(responseCode = "401", description = "Usuario no autenticado")
    })
    @GetMapping("/propietario/{propietarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Mascota>>>
            listarMascotasPorPropietario(
                    @PathVariable Long propietarioId) { 
        acceso.usuarioId(propietarioId);

        List<EntityModel<Mascota>> mascotas =
                mascotaService.listarMascotasPorPropietario(propietarioId)
                        .stream()
                        .map(mascota -> agregarEnlaces(
                                mascota, propietarioId))
                        .collect(Collectors.toList());

        CollectionModel<EntityModel<Mascota>> coleccion =
                CollectionModel.of(mascotas);

        coleccion.add(
                linkTo(methodOn(MascotaController.class)
                        .listarMascotasPorPropietario(propietarioId))
                        .withSelfRel()
        );

        return ResponseEntity.ok(coleccion);
    }

    private EntityModel<Mascota> agregarEnlaces(
            Mascota mascota, Long propietarioId) {

        EntityModel<Mascota> recurso = EntityModel.of(mascota);

        recurso.add(
                linkTo(methodOn(MascotaController.class)
                        .obtenerMascotaPorId(mascota.getId()))
                        .withSelfRel()
        );

        recurso.add(
                linkTo(methodOn(MascotaController.class)
                        .actualizarMascota(mascota.getId(), null))
                        .withRel("actualizar")
        );

        recurso.add(
                linkTo(methodOn(MascotaController.class)
                        .eliminarMascota(mascota.getId()))
                        .withRel("eliminar")
        );

        if (propietarioId != null) {
            recurso.add(
                    linkTo(methodOn(MascotaController.class)
                            .listarMascotasPorPropietario(propietarioId))
                            .withRel("mascotas-propietario")
            );
        }

        return recurso;
    }
}

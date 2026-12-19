
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Cita;
import com.petsalud.backendpetsalud.service.CitaService;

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name="bearerAuth")
@RestController
@RequestMapping("/api/citas")
@Tag(
    name = "Citas",
    description = "Gestion de citas veterinarias de PETSALUD"
)
public class CitaController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;

    @Autowired
    private CitaService citaService;

    @Operation(
        summary = "Agendar cita",
        description = "Registra una nueva cita para una mascota con un veterinario"
    )
    @ApiResponse(responseCode = "200", description = "Cita registrada correctamente")
    @PostMapping
    public ResponseEntity<EntityModel<Cita>> agendarCita(@jakarta.validation.Valid @RequestBody SolicitudCita body) {
        Long mascotaId=body.mascotaId(); Long veterinarioId=body.veterinarioId(); String motivo=body.motivo();
        acceso.mascotaId(mascotaId);
        LocalDateTime fechaHoraParsed=body.fechaHora();

        Cita nuevaCita = citaService.agendarCita(
                mascotaId,
                veterinarioId,
                fechaHoraParsed,
                motivo
        );

        var modelo = crearModelo(nuevaCita);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar cita por ID",
        description = "Obtiene los datos de una cita veterinaria"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Cita encontrada"),
        @ApiResponse(responseCode = "404", description = "Cita no encontrada")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Cita>> obtenerCitaPorId(
            @Parameter(description = "ID de la cita")
            @PathVariable Long id) {

        return citaService.obtenerCitaPorId(id)
                .map(cita -> {acceso.exigir(acceso.cita(cita));return ResponseEntity.ok(crearModelo(cita));})
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Actualizar estado de cita",
        description = "Modifica el estado de una cita existente"
    )
    @ApiResponse(responseCode = "200", description = "Estado actualizado")
    @PutMapping("/{id}/estado")
    public ResponseEntity<EntityModel<Cita>> actualizarEstadoCita(
            @PathVariable Long id,
            @Parameter(description = "Nuevo estado de la cita")
            @RequestParam String estado) {

        verificar(id);
        Cita citaActualizada =
                citaService.actualizarEstadoCita(id, estado);

        return ResponseEntity.ok(crearModelo(citaActualizada));
    }

    @Operation(
        summary = "Cancelar cita",
        description = "Cancela una cita veterinaria registrada"
    )
    @ApiResponse(responseCode = "204", description = "Cita cancelada correctamente")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarCita(@PathVariable Long id) {

        verificar(id);
        citaService.cancelarCita(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Listar citas por mascota",
        description = "Obtiene las citas asociadas a una mascota"
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @GetMapping("/mascota/{mascotaId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorMascota(
            @PathVariable Long mascotaId) {

        List<EntityModel<Cita>> citas =
                citaService.listarCitasPorMascota(mascotaId)
                        .stream()
                        .filter(acceso::cita)
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        citas,
                        linkTo(methodOn(CitaController.class)
                                .listarCitasPorMascota(mascotaId))
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Listar citas por veterinario",
        description = "Obtiene las citas asignadas a un veterinario"
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @GetMapping("/veterinario/{veterinarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasPorVeterinario(
            @PathVariable Long veterinarioId) {

        List<EntityModel<Cita>> citas =
                citaService.listarCitasPorVeterinario(veterinarioId)
                        .stream()
                        .filter(acceso::cita)
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        citas,
                        linkTo(methodOn(CitaController.class)
                                .listarCitasPorVeterinario(veterinarioId))
                                .withSelfRel()
                )
        );
    }

    @Operation(
        summary = "Listar citas entre fechas",
        description = "Consulta las citas dentro de un periodo determinado"
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido")
    @GetMapping("/entre-fechas")
    public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitasEntreFechas(
            @Parameter(example = "2026-12-01T00:00:00")
            @RequestParam String inicio,

            @Parameter(example = "2026-12-31T23:59:59")
            @RequestParam String fin) {

        LocalDateTime inicioParsed = LocalDateTime.parse(inicio);
        LocalDateTime finParsed = LocalDateTime.parse(fin);

        List<EntityModel<Cita>> citas =
                citaService.listarCitasEntreFechas(inicioParsed, finParsed)
                        .stream()
                        .filter(acceso::cita)
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        citas,
                        linkTo(methodOn(CitaController.class)
                                .listarCitasEntreFechas(inicio, fin))
                                .withSelfRel()
                )
        );
    }

    public record SolicitudCita(@jakarta.validation.constraints.NotNull Long mascotaId,@jakarta.validation.constraints.NotNull Long veterinarioId,@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Future LocalDateTime fechaHora,@jakarta.validation.constraints.NotBlank String motivo) {}
    @Autowired private com.petsalud.backendpetsalud.repository.CitaRepository citasRepo;
    @GetMapping public ResponseEntity<CollectionModel<EntityModel<Cita>>> listarCitas(){return ResponseEntity.ok(CollectionModel.of(citasRepo.findAll().stream().filter(acceso::cita).map(this::crearModelo).toList(),linkTo(CitaController.class).withSelfRel()));}
    private void verificar(Long id){acceso.exigir(acceso.cita(citaService.obtenerCitaPorId(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND))));}
    // Generacion de enlaces HATEOAS
    private EntityModel<Cita> crearModelo(Cita cita) {

        return EntityModel.of(
                cita,

                linkTo(methodOn(CitaController.class)
                        .obtenerCitaPorId(cita.getId()))
                        .withSelfRel(),

                linkTo(CitaController.class).slash(cita.getId()).slash("estado")
                        .withRel("actualizar-estado"),

                linkTo(methodOn(CitaController.class)
                        .cancelarCita(cita.getId()))
                        .withRel("cancelar")
        );
    }
}

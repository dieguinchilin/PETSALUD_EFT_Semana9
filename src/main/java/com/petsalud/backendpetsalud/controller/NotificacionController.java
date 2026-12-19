package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Notificacion;
import com.petsalud.backendpetsalud.service.NotificacionService;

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
@RequestMapping("/api/notificaciones")
@Tag(
    name = "Notificaciones",
    description = "Gestion de notificaciones de PETSALUD"
)
public class NotificacionController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;
    @Autowired private com.petsalud.backendpetsalud.repository.NotificacionRepository accesoRepo;
    private void verificarId(Long id){var recurso=accesoRepo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND)); acceso.exigir(acceso.usuario(recurso.getUsuario()));}

    @Autowired
    private NotificacionService notificacionService;

    @Operation(
        summary = "Enviar notificacion",
        description = "Registra una notificacion para un usuario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Notificacion registrada correctamente"
    )
    @PostMapping("/usuario/{usuarioId}")
    public ResponseEntity<EntityModel<Notificacion>> enviarNotificacion(
            @Parameter(description = "ID del usuario")
            @PathVariable Long usuarioId,
            @RequestBody Notificacion notificacion) { 
        acceso.usuarioId(usuarioId);

        Notificacion nuevaNotificacion =
                notificacionService.enviarNotificacion(
                        usuarioId,
                        notificacion
                );

        var modelo = crearModelo(nuevaNotificacion);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar notificacion por ID",
        description = "Obtiene una notificacion especifica"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Notificacion encontrada"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Notificacion no encontrada"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Notificacion>> obtenerNotificacionPorId(
            @PathVariable Long id) {
        verificarId(id);

        return notificacionService.obtenerNotificacionPorId(id)
                .map(notificacion ->
                        ResponseEntity.ok(crearModelo(notificacion)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Listar notificaciones por usuario",
        description = "Obtiene todas las notificaciones de un usuario"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesPorUsuario(
            @PathVariable Long usuarioId) { 
        acceso.usuarioId(usuarioId);

        List<EntityModel<Notificacion>> notificaciones =
                notificacionService.listarNotificacionesPorUsuario(usuarioId)
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        notificaciones,
                        linkTo(methodOn(NotificacionController.class)
                                .listarNotificacionesPorUsuario(usuarioId))
                                .withSelfRel(),

                        linkTo(methodOn(NotificacionController.class)
                                .listarNotificacionesNoLeidas(usuarioId))
                                .withRel("no-leidas")
                )
        );
    }

    @Operation(
        summary = "Listar notificaciones no leidas",
        description = "Obtiene las notificaciones pendientes de lectura"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping("/usuario/{usuarioId}/no-leidas")
    public ResponseEntity<CollectionModel<EntityModel<Notificacion>>> listarNotificacionesNoLeidas(
            @PathVariable Long usuarioId) { 
        acceso.usuarioId(usuarioId);

        List<EntityModel<Notificacion>> notificaciones =
                notificacionService.listarNotificacionesNoLeidas(usuarioId)
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        notificaciones,
                        linkTo(methodOn(NotificacionController.class)
                                .listarNotificacionesNoLeidas(usuarioId))
                                .withSelfRel(),

                        linkTo(methodOn(NotificacionController.class)
                                .listarNotificacionesPorUsuario(usuarioId))
                                .withRel("todas")
                )
        );
    }

    @Operation(
        summary = "Marcar notificacion como leida",
        description = "Actualiza el estado de lectura de una notificacion"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Notificacion marcada como leida"
    )
    @PutMapping("/{id}/leida")
    public ResponseEntity<Void> marcarComoLeida(
            @PathVariable Long id) {
        verificarId(id);

        notificacionService.marcarComoLeida(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Eliminar notificacion",
        description = "Elimina una notificacion registrada"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Notificacion eliminada correctamente"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarNotificacion(
            @PathVariable Long id) {
        verificarId(id);

        notificacionService.eliminarNotificacion(id);

        return ResponseEntity.noContent().build();
    }

    // Generacion de enlaces HATEOAS
    private EntityModel<Notificacion> crearModelo(
            Notificacion notificacion) {

        return EntityModel.of(
                notificacion,

                linkTo(methodOn(NotificacionController.class)
                        .obtenerNotificacionPorId(notificacion.getId()))
                        .withSelfRel(),

                linkTo(methodOn(NotificacionController.class)
                        .marcarComoLeida(notificacion.getId()))
                        .withRel("marcar-leida"),

                linkTo(methodOn(NotificacionController.class)
                        .eliminarNotificacion(notificacion.getId()))
                        .withRel("eliminar")
        );
    }
}
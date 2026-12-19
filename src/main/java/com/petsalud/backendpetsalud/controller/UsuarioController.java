
package com.petsalud.backendpetsalud.controller;

import com.petsalud.backendpetsalud.entity.Usuario;
import com.petsalud.backendpetsalud.service.UsuarioService;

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
@RequestMapping("/api/usuarios")
@Tag(
    name = "Usuarios",
    description = "Gestion de usuarios de PETSALUD"
)
public class UsuarioController {
    @Autowired private com.petsalud.backendpetsalud.security.Acceso acceso;
    @Autowired private com.petsalud.backendpetsalud.repository.UsuarioRepository accesoRepo;
    private void verificarId(Long id){var recurso=accesoRepo.findById(id).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND)); acceso.exigir(acceso.usuario(recurso));}

    @Autowired
    private UsuarioService usuarioService;

    @Operation(
        summary = "Registrar usuario",
        description = "Registra un nuevo usuario en el sistema"
    )
    @ApiResponse(
        responseCode = "201",
        description = "Usuario registrado correctamente"
    )
    @PostMapping("/registro")
    public ResponseEntity<EntityModel<Usuario>> registrarUsuario(
            @RequestBody Usuario usuario) {

        Usuario nuevoUsuario =
                usuarioService.registrarUsuario(usuario);

        var modelo = crearModelo(nuevoUsuario);
        return ResponseEntity.created(modelo.getRequiredLink("self").toUri()).body(modelo);
    }

    @Operation(
        summary = "Consultar usuario por ID",
        description = "Obtiene los datos de un usuario registrado"
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Usuario encontrado"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Usuario no encontrado"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> obtenerUsuarioPorId(
            @Parameter(description = "ID del usuario")
            @PathVariable Long id) {
        verificarId(id);

        return usuarioService.obtenerUsuarioPorId(id)
                .map(usuario ->
                        ResponseEntity.ok(crearModelo(usuario)))
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Actualizar usuario",
        description = "Modifica los datos de un usuario existente"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Usuario actualizado correctamente"
    )
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<Usuario>> actualizarUsuario(
            @Parameter(description = "ID del usuario")
            @PathVariable Long id,
            @RequestBody Usuario usuario) {
        verificarId(id);

        Usuario usuarioActualizado =
                usuarioService.actualizarUsuario(id, usuario);

        return ResponseEntity.ok(crearModelo(usuarioActualizado));
    }

    @Operation(
        summary = "Eliminar usuario",
        description = "Elimina un usuario registrado en el sistema"
    )
    @ApiResponse(
        responseCode = "204",
        description = "Usuario eliminado correctamente"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarUsuario(
            @Parameter(description = "ID del usuario")
            @PathVariable Long id) {
        verificarId(id);

        usuarioService.eliminarUsuario(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Listar usuarios",
        description = "Obtiene el listado de usuarios registrados"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Listado obtenido correctamente"
    )
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<Usuario>>> listarUsuarios() {

        List<EntityModel<Usuario>> usuarios =
                usuarioService.listarUsuarios()
                        .stream()
                        .map(this::crearModelo)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(
                CollectionModel.of(
                        usuarios,
                        linkTo(methodOn(UsuarioController.class)
                                .listarUsuarios())
                                .withSelfRel()
                )
        );
    }

    // Generacion de enlaces HATEOAS
    private EntityModel<Usuario> crearModelo(Usuario usuario) {

        return EntityModel.of(
                usuario,

                linkTo(methodOn(UsuarioController.class)
                        .obtenerUsuarioPorId(usuario.getId()))
                        .withSelfRel(),

                linkTo(methodOn(UsuarioController.class)
                        .actualizarUsuario(usuario.getId(), null))
                        .withRel("actualizar"),

                linkTo(methodOn(UsuarioController.class)
                        .eliminarUsuario(usuario.getId()))
                        .withRel("eliminar")
        );
    }
}
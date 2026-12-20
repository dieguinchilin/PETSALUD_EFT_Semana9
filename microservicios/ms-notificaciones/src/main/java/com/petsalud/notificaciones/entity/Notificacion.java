package com.petsalud.notificaciones.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mensaje;

    private String tipo; // Ejemplos: "PromociÃ³n", "Recordatorio", "Evento"

    private LocalDateTime fecha;

    private Boolean leida;

    // Relaciones
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
}

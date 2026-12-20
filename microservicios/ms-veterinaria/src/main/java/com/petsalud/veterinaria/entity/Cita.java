package com.petsalud.veterinaria.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Entity
@Table(name = "citas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime fechaHora;

    private String estado;

    private String motivo;

    // Relacion con la mascota
    @ManyToOne
    @JoinColumn(name = "mascota_id")
    @JsonIgnoreProperties({"citas", "expedientesMedicos"})
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Mascota mascota;

    // Relacion con el veterinario
    @Column(name = "veterinario_id", nullable = false)
    private Long veterinarioId;
}

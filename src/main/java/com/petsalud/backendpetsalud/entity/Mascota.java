package com.petsalud.backendpetsalud.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "mascotas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Mascota {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String especie;

    private String raza;

    private LocalDate fechaNacimiento;

    private String sexo;

    // Relacion con el propietario
    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @JsonIgnoreProperties({
        "mascotas",
        "ventas",
        "recompensas",
        "notificaciones"
    })
    private Usuario propietario;

    // Relacion con las citas
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<Cita> citas;

    // Relacion con los expedientes medicos
    @OneToMany(mappedBy = "mascota", cascade = CascadeType.ALL)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private List<ExpedienteMedico> expedientesMedicos;
}

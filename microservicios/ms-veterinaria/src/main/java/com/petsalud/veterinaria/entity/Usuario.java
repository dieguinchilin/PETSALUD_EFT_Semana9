package com.petsalud.veterinaria.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class Usuario {
    private Long id;
    private String email;
    private String nombre;
    private String rol;
}

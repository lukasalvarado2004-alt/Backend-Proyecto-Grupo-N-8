package com.sonidovivo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaEntradaDTO(

    @NotBlank(message = "El nombre de la categoría es obligatorio.")
    @Size(min = 2, max = 80,
          message = "El nombre debe tener entre 2 y 80 caracteres.")
    String nombre

) {}
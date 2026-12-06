package com.sonidovivo.backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

public record ProductoEntradaDTO(

    @NotNull(message = "La categoría es obligatoria")
    Long idCategoria,

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 150)
    String nombre,

    String marca,

    String modelo,

    @Size(max = 500)
    String descripcion,

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01")
    @Digits(integer = 8, fraction = 2)
    BigDecimal precio,

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0)
    Integer stock,

    @Size(max = 255)
    String imagenUrl,
    Boolean esOferta

) {
    public ProductoEntradaDTO {
        nombre = nombre == null ? null : nombre.strip();
        marca = marca == null ? null : marca.strip();
        modelo = modelo == null ? null : modelo.strip();
        descripcion = descripcion == null ? null : descripcion.strip();
        imagenUrl = imagenUrl == null ? null : imagenUrl.strip();
    }

    @AssertTrue(message = "La marca admite hasta 100 bytes.")
    public boolean isMarcaValida() {
        return cabeEnColumna(marca);
    }

    @AssertTrue(message = "El modelo admite hasta 100 bytes.")
    public boolean isModeloValido() {
        return cabeEnColumna(modelo);
    }

    private static boolean cabeEnColumna(String valor) {
        return valor == null || valor.getBytes(StandardCharsets.UTF_8).length <= 100;
    }
}

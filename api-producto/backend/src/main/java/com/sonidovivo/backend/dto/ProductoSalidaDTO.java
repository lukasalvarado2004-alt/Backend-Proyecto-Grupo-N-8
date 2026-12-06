package com.sonidovivo.backend.dto;
import java.math.BigDecimal;

public record ProductoSalidaDTO(
    Long id,
    Long idCategoria,
    String nombreCategoria,
    String nombre,
    String marca,
    String modelo,
    String descripcion,
    BigDecimal precio,
    Integer stock,
    String imagenUrl,
    boolean activo, boolean esOferta
){}

package com.sonidovivo.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoPedidoRequest {

    @NotBlank(message = "El estado es obligatorio")
    @Pattern(
        regexp = "PENDIENTE|PREPARANDO|DESPACHADO|EN CAMINO|LISTO PARA RETIRO|ENTREGADO",
        message = "Estado inválido. Valores permitidos: PENDIENTE, PREPARANDO, DESPACHADO, EN CAMINO, LISTO PARA RETIRO, ENTREGADO"
    )
    private String estado;
}
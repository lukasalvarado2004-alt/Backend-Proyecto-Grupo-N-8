package com.sonidovivo.backend.dto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
public record PedidoEntradaDTO(
    @Pattern(regexp="DESPACHO|RETIRO") String modalidad,
    @Size(max=500) String direccionEnvio,
    @NotEmpty @Size(max=100) List<@NotNull @Valid Item> detalles
) {
    @AssertTrue(message="Indica la dirección de despacho o el punto de retiro")
    public boolean isDestinoValido() { return direccionEnvio != null && !direccionEnvio.isBlank(); }
    public record Item(@NotNull @Positive Long idProducto,
                       @NotNull @Min(1) @Max(1000000) Integer cantidad) {}
}

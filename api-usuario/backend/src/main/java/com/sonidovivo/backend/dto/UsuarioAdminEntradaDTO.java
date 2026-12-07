package com.sonidovivo.backend.dto;

import jakarta.validation.constraints.*;

public record UsuarioAdminEntradaDTO(
    @NotBlank @Size(min = 2, max = 80) String nombre,
    @NotBlank @Email @Size(max = 254) String correo,
    @NotBlank @Size(min = 8, max = 72) String contrasena,
    @NotBlank @Pattern(regexp = "\\+?[0-9]{8,15}") String telefono,
    @NotBlank @Size(min = 2, max = 80) String direccion,
    @NotBlank @Pattern(regexp = "(?i)ADMIN|ADMINISTRADOR|VENDEDOR|CLIENTE",
                       message = "debe ser ADMIN, VENDEDOR o CLIENTE") String rol
) {
    public UsuarioAdminEntradaDTO {
        nombre = nombre == null ? null : nombre.strip();
        direccion = direccion == null ? null : direccion.strip();
        correo = correo == null ? null : correo.strip();
        rol = rol == null ? null : rol.strip();
    }

    @Override
    public String toString() {
        return "UsuarioAdminEntradaDTO[datos protegidos]";
    }
}

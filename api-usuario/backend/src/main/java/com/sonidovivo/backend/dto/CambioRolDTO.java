package com.sonidovivo.backend.dto;



import jakarta.validation.constraints.NotBlank;


public record CambioRolDTO(@NotBlank String rol) {}

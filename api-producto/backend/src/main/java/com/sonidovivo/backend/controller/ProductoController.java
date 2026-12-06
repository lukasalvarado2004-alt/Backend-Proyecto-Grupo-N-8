package com.sonidovivo.backend.controller;

import com.sonidovivo.backend.dto.*;
import com.sonidovivo.backend.model.Categoria;
import com.sonidovivo.backend.service.ProductoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productos;

    // ============================
    // ENDPOINTS DE CATEGORÍAS
    // ============================

    @GetMapping("/categorias")
    public List<Categoria> categorias() {

        return productos.listarCategorias();
    }

    @Operation(
        summary = "Crear categoría",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping("/categorias")
    public ResponseEntity<Categoria> crearCategoria(
            @Valid @RequestBody CategoriaEntradaDTO d,
            @AuthenticationPrincipal Jwt actor) {

        Categoria creada = productos.crearCategoria(d, actor);

        return ResponseEntity.status(201).body(creada);
    }

    @Operation(
        summary = "Actualizar categoría",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/categorias/{id}")
    public Categoria actualizarCategoria(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaEntradaDTO d,
            @AuthenticationPrincipal Jwt actor) {

        return productos.actualizarCategoria(id, d, actor);
    }

    @Operation(
        summary = "Eliminar categoría",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping("/categorias/{id}")
    public ResponseEntity<Void> eliminarCategoria(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt actor) {

        productos.eliminarCategoria(id, actor);

        return ResponseEntity.noContent().build();
    }

    // ============================
    // ENDPOINTS DE PRODUCTOS
    // ============================

    @GetMapping
    public List<ProductoSalidaDTO> listar() {

        return productos.listarActivos();
    }

    public record AjusteStock(@jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(0) Integer anterior,
                             @jakarta.validation.constraints.NotNull @jakarta.validation.constraints.Min(0) Integer stock) {}

    @PatchMapping("/{id}/stock")
    public ProductoSalidaDTO actualizarStock(@PathVariable Long id, @Valid @RequestBody AjusteStock ajuste) {
        return productos.actualizarStock(id, ajuste.anterior(), ajuste.stock());
    }

    @GetMapping("/{id}")
    public ProductoSalidaDTO buscar(@PathVariable Long id) {

        return productos.buscarPorId(id);
    }

    @GetMapping("/categoria/{id}")
    public List<ProductoSalidaDTO> listarPorCategoria(
            @PathVariable Long id) {

        return productos.listarPorCategoria(id);
    }

    @Operation(
        summary = "Crear producto",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PostMapping
    public ResponseEntity<ProductoSalidaDTO> crear(
            @Valid @RequestBody ProductoEntradaDTO d,
            @AuthenticationPrincipal Jwt actor) {

        var creado = productos.crear(d, actor);

        return ResponseEntity.created(
            URI.create("/api/v1/productos/" + creado.id())
        ).body(creado);
    }

    @Operation(
        summary = "Actualizar producto",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @PutMapping("/{id}")
    public ProductoSalidaDTO actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoEntradaDTO d,
            @AuthenticationPrincipal Jwt actor) {

        return productos.actualizar(id, d, actor);
    }

    @Operation(
        summary = "Eliminar producto",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt actor) {

        productos.eliminar(id, actor);

        return ResponseEntity.noContent().build();
    }
}
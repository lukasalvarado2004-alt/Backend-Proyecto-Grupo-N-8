package com.sonidovivo.backend.service;

import com.sonidovivo.backend.dto.CategoriaEntradaDTO;
import com.sonidovivo.backend.dto.ProductoEntradaDTO;
import com.sonidovivo.backend.dto.ProductoSalidaDTO;
import com.sonidovivo.backend.exception.RecursoNoEncontradoException;
import com.sonidovivo.backend.model.Categoria;
import com.sonidovivo.backend.model.Producto;
import com.sonidovivo.backend.repository.CategoriaRepository;
import com.sonidovivo.backend.repository.ProductoRepository;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productos;
    private final CategoriaRepository categorias;

    // =====================================
    // GESTIÓN DE CATEGORÍAS
    // =====================================

    public List<Categoria> listarCategorias() {
        return categorias.findAll(Sort.by("nombre"));
    }

    @Transactional
    public Categoria crearCategoria(CategoriaEntradaDTO d, Jwt actor) {

        comprobarPermiso(actor);

        String nombre = d.nombre().trim();

        if (nombre.length() < 2) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre debe tener al menos 2 caracteres."
            );
        }

        if (categorias.existsByNombreIgnoreCase(nombre)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "La categoría ya existe."
            );
        }

        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);

        return categorias.saveAndFlush(categoria);
    }

    @Transactional
    public Categoria actualizarCategoria(
            Long id,
            CategoriaEntradaDTO d,
            Jwt actor) {

        comprobarPermiso(actor);

        Categoria categoria = categorias.findById(id)
            .orElseThrow(() ->
                new RecursoNoEncontradoException(
                    "Categoría no encontrada."
                )
            );

        String nombre = d.nombre().trim();

        if (nombre.length() < 2) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "El nombre debe tener al menos 2 caracteres."
            );
        }

        if (categorias.existsByNombreIgnoreCaseAndIdCategoriaNot(
                nombre, id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Ya existe una categoría con ese nombre."
            );
        }

        categoria.setNombre(nombre);

        return categorias.saveAndFlush(categoria);
    }

    @Transactional
    public void eliminarCategoria(Long id, Jwt actor) {

        comprobarPermiso(actor);

        Categoria categoria = categorias.findById(id)
            .orElseThrow(() ->
                new RecursoNoEncontradoException(
                    "Categoría no encontrada."
                )
            );

        if (productos.existsByCategoriaIdCategoria(id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "No se puede eliminar una categoría con productos asociados."
            );
        }

        categorias.delete(categoria);
        categorias.flush();
    }

    // =====================================
    // GESTIÓN DE PRODUCTOS
    // =====================================

    public List<ProductoSalidaDTO> listarActivos() {

        return productos.findByActivo(1).stream()
            .map(this::salida)
            .toList();
    }

    public List<ProductoSalidaDTO> listarPorCategoria(
            Long idCategoria) {

        return productos
            .findByCategoriaIdCategoriaAndActivo(idCategoria, 1)
            .stream()
            .map(this::salida)
            .toList();
    }

    public ProductoSalidaDTO buscarPorId(Long id) {

        return salida(obtenerActivo(id));
    }

    @Transactional
    public ProductoSalidaDTO crear(
            ProductoEntradaDTO d,
            Jwt actor) {

        comprobarPermiso(actor);

        var categoria = obtenerCategoria(d.idCategoria());

        var p = new Producto();

        p.setCategoria(categoria);
        p.setNombre(d.nombre());
        p.setMarca(d.marca());
        p.setModelo(d.modelo());
        guardarDescripcion(p, d);
        p.setPrecio(d.precio());
        p.setStock(d.stock());
        p.setImagenUrl(d.imagenUrl());
        p.setActivo(1);

        return salida(productos.saveAndFlush(p));
    }

    @Transactional
    public ProductoSalidaDTO actualizar(
            Long id,
            ProductoEntradaDTO d,
            Jwt actor) {

        comprobarPermiso(actor);

        var p = obtenerActivo(id);
        var categoria = obtenerCategoria(d.idCategoria());

        p.setCategoria(categoria);
        p.setNombre(d.nombre());

        if (d.marca() != null) {
            p.setMarca(d.marca());
        }

        if (d.modelo() != null) {
            p.setModelo(d.modelo());
        }

        guardarDescripcion(p, d);
        p.setPrecio(d.precio());
        p.setStock(d.stock());
        p.setImagenUrl(d.imagenUrl());

        return salida(p);
    }

    @Transactional
    public void eliminar(Long id, Jwt actor) {

        comprobarPermiso(actor);

        var p = obtenerActivo(id);

        p.setActivo(0);
    }

    // =====================================
    // VALIDACIONES Y MÉTODOS PRIVADOS
    // =====================================

    private void comprobarPermiso(Jwt actor) {

        if (actor == null ||
            !("ADMIN".equals(actor.getClaimAsString("rol")) || "ADMINISTRADOR".equals(actor.getClaimAsString("rol"))
            || "VENDEDOR".equals(actor.getClaimAsString("rol")))) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Acceso denegado: se requiere rol de administrador o vendedor."
            );
        }
    }

    @Transactional
    public ProductoSalidaDTO actualizarStock(Long id, Integer anterior, Integer stock) {
        if (productos.ajustarStock(id, anterior, stock) != 1)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El stock cambió. Revisa el inventario actualizado.");
        return salida(obtenerActivo(id));
    }

    private Producto obtenerActivo(Long id) {

        return productos.findByIdProductoAndActivo(id, 1)
            .orElseThrow(() ->
                new RecursoNoEncontradoException(
                    "Producto no encontrado."
                )
            );
    }

    private Categoria obtenerCategoria(Long idCategoria) {

        return categorias.findById(idCategoria)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La categoría especificada no existe."
                )
            );
    }



    private static final String OFERTA = "[SonidoVivo:oferta]\n";
    private static final String TEXTO = "[SonidoVivo:texto]\n";

    private static boolean esOferta(String texto) {
        return texto != null && texto.startsWith(OFERTA);
    }

    private static String descripcionPublica(String texto) {
        if (esOferta(texto)) return texto.substring(OFERTA.length());
        if (texto != null && texto.startsWith(TEXTO)) return texto.substring(TEXTO.length());
        return texto;
    }

    private static void guardarDescripcion(Producto producto, ProductoEntradaDTO entrada) {
        String texto = entrada.descripcion();
        boolean oferta = entrada.esOferta() != null ? entrada.esOferta() : esOferta(producto.getDescripcion());
        if (oferta) producto.setDescripcion(OFERTA + (texto == null ? "" : texto));
        else if (texto != null && (texto.startsWith(TEXTO) || texto.startsWith(OFERTA))) producto.setDescripcion(TEXTO + texto);
        else producto.setDescripcion(texto);
    }

    private ProductoSalidaDTO salida(Producto p) {

        return new ProductoSalidaDTO(
            p.getIdProducto(),
            p.getCategoria().getIdCategoria(),
            p.getCategoria().getNombre(),
            p.getNombre(),
            p.getMarca(),
            p.getModelo(),
            descripcionPublica(p.getDescripcion()),
            p.getPrecio(),
            p.getStock(),
            p.getImagenUrl(),
            p.getActivo() == 1, esOferta(p.getDescripcion())
        );
    }
}
package com.sonidovivo.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sonidovivo.backend.model.Producto;
import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    List<Producto> findByActivo(Integer activo);

    List<Producto> findByCategoriaIdCategoriaAndActivo(
        Long idCategoria,
        Integer activo
    );

    Optional<Producto> findByIdProductoAndActivo(
        Long idProducto,
        Integer activo
    );

    @org.springframework.data.jpa.repository.Modifying(clearAutomatically = true)
    @org.springframework.data.jpa.repository.Query("update Producto p set p.stock = :nuevo where p.idProducto = :id and p.activo = 1 and p.stock = :anterior")
    int ajustarStock(Long id, Integer anterior, Integer nuevo);

    boolean existsByCategoriaIdCategoria(Long idCategoria);
}
package com.sonidovivo.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.sonidovivo.backend.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdCategoriaNot(
        String nombre,
        Long idCategoria
    );
}
package com.sonidovivo.backend.repository;

import com.sonidovivo.backend.model.Rol;
import com.sonidovivo.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<Usuario> findByNombre(Rol rol);
}

package com.sonidovivo.backend.repository;
import com.sonidovivo.backend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
    @Query(value = "SELECT r.NOMBRE FROM USUARIOS u JOIN ROLES r ON r.ID_ROL = u.ID_ROL WHERE u.ID_USUARIO = :id", nativeQuery = true)
    Optional<String> buscarRol(@Param("id") Long id);
}

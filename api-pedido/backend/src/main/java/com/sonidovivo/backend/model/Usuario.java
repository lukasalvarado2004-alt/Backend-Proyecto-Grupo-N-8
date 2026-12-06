package com.sonidovivo.backend.model;
import jakarta.persistence.*;
import lombok.Getter;
@Entity
@Table(name="USUARIOS")
@Getter
public class Usuario {
    @Id @Column(name="ID_USUARIO") private Long idUsuario;
}

package com.robles.pasteleria.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;

@Data
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @NotBlank(message = "El usuario es obligatorio.")
    @Size(max = 30, message = "El usuario no puede tener más de 30 caracteres.")
    @Column(unique = true, length = 30)
    private String username;

    @Column(length = 100)
    private String password;

    @NotBlank(message = "El nombre es obligatorio.")
    @Size(max = 40, message = "El nombre no puede tener más de 40 caracteres.")
    @Column(length = 40)
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios.")
    @Size(max = 60, message = "Los apellidos no pueden tener más de 60 caracteres.")
    @Column(length = 60)
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio.")
    @Email(message = "El correo no tiene un formato válido.")
    @Size(max = 75, message = "El correo no puede tener más de 75 caracteres.")
    @Column(unique = true, length = 75)
    private String correo;

    private boolean activo;

    @Column(name = "token_activacion", length = 64)
    private String tokenActivacion;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> roles = new HashSet<>();

    public boolean tieneRol(String nombreRol) {
        return roles != null && roles.stream().anyMatch(r -> r.getNombre().equals(nombreRol));
    }
}
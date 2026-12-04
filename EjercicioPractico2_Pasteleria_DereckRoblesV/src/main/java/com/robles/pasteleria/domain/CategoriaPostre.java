package com.robles.pasteleria.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "categoria_postre")
public class CategoriaPostre implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    @Column(unique = true, nullable = false, length = 40)
    @NotBlank(message = "El nombre no puede estar vacío.")
    @Size(max = 40, message = "El nombre no puede tener más de 40 caracteres.")
    private String nombre;

    @Column(length = 150)
    @Size(max = 150, message = "La descripción no puede tener más de 150 caracteres.")
    private String descripcion;

    @Column(name = "activo")
    private boolean activo;

    @OneToMany(mappedBy = "categoria")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Postre> postres;
}
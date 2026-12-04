package com.robles.pasteleria.repository;

import com.robles.pasteleria.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    public Optional<Usuario> findByUsernameAndActivoTrue(String username);

    public Optional<Usuario> findByUsername(String username);

    public Optional<Usuario> findByCorreo(String correo);

    public Optional<Usuario> findByTokenActivacion(String tokenActivacion);

    public List<Usuario> findAllByOrderByUsernameAsc();

    public boolean existsByUsername(String username);

    public boolean existsByCorreo(String correo);
}
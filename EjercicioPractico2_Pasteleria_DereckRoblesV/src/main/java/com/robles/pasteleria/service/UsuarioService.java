package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.Rol;
import com.robles.pasteleria.domain.Usuario;
import java.util.List;
import java.util.Optional;

public interface UsuarioService {
    public List<Usuario> getUsuarios();

    public Optional<Usuario> getUsuario(Integer idUsuario);

    public Optional<Usuario> getUsuarioPorUsername(String username);

    public List<Rol> getRoles();

    public void save(Usuario usuario, List<Integer> idRoles);

    public Usuario cambiarEstado(Integer idUsuario);

    public void delete(Integer idUsuario);
}
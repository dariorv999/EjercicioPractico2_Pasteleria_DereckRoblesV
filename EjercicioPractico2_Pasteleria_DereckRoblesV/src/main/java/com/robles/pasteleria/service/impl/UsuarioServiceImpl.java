package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.Rol;
import com.robles.pasteleria.domain.Usuario;
import com.robles.pasteleria.repository.RolRepository;
import com.robles.pasteleria.repository.UsuarioRepository;
import com.robles.pasteleria.service.UsuarioService;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByUsernameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Usuario> getUsuarioPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    @Override
    @Transactional
    public void save(Usuario usuario, List<Integer> idRoles) {
        Usuario destino;
        if (usuario.getIdUsuario() == null) {
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria para nuevos usuarios.");
            }
            destino = new Usuario();
            destino.setPassword(passwordEncoder.encode(usuario.getPassword()));
        } else {
            destino = usuarioRepository.findById(usuario.getIdUsuario())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario a modificar no encontrado."));
            if (usuario.getPassword() != null && !usuario.getPassword().isBlank()) {
                destino.setPassword(passwordEncoder.encode(usuario.getPassword()));
            }
        }

        final Integer idUser = usuario.getIdUsuario();
        usuarioRepository.findByUsername(usuario.getUsername())
                .filter(u -> idUser == null || !u.getIdUsuario().equals(idUser))
                .ifPresent(u -> {
                    throw new DataIntegrityViolationException("El usuario ya está en uso.");
                });
        usuarioRepository.findByCorreo(usuario.getCorreo())
                .filter(u -> idUser == null || !u.getIdUsuario().equals(idUser))
                .ifPresent(u -> {
                    throw new DataIntegrityViolationException("El correo ya está en uso por otro usuario.");
                });

        destino.setUsername(usuario.getUsername());
        destino.setNombre(usuario.getNombre());
        destino.setApellidos(usuario.getApellidos());
        destino.setCorreo(usuario.getCorreo());
        destino.setActivo(usuario.isActivo());
        if (destino.isActivo()) {
            destino.setTokenActivacion(null);
        }

        var roles = new HashSet<Rol>();
        if (idRoles != null && !idRoles.isEmpty()) {
            roles.addAll(rolRepository.findAllById(idRoles));
        }
        destino.setRoles(roles);

        usuarioRepository.save(destino);
    }

    @Override
    @Transactional
    public Usuario cambiarEstado(Integer idUsuario) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("El usuario con ID " + idUsuario + " no existe."));
        usuario.setActivo(!usuario.isActivo());
        if (usuario.isActivo()) {
            usuario.setTokenActivacion(null);
        }
        return usuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public void delete(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {
            throw new IllegalArgumentException("El usuario con ID " + idUsuario + " no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
            usuarioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el usuario. Tiene pedidos asociados.", e);
        }
    }
}
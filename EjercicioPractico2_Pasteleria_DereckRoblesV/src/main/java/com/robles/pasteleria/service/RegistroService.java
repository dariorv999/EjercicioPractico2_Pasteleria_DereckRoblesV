package com.robles.pasteleria.service;

import com.robles.pasteleria.domain.Usuario;
import org.springframework.ui.Model;

public interface RegistroService {
    public Model crearUsuario(Model model, Usuario usuario);

    public Model activar(Model model, String token);

    public boolean existeUsername(String username);

    public boolean existeCorreo(String correo);
}
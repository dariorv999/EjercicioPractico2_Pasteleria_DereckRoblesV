package com.robles.pasteleria.service.impl;

import com.robles.pasteleria.domain.Rol;
import com.robles.pasteleria.domain.Usuario;
import com.robles.pasteleria.repository.RolRepository;
import com.robles.pasteleria.repository.UsuarioRepository;
import com.robles.pasteleria.service.CorreoService;
import com.robles.pasteleria.service.RegistroService;
import jakarta.mail.MessagingException;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

@Service
public class RegistroServiceImpl implements RegistroService {
    private final CorreoService correoService;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageSource messageSource;

    @Value("${servidor.http}")
    private String servidor;

    public RegistroServiceImpl(CorreoService correoService,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            MessageSource messageSource) {
        this.correoService = correoService;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.messageSource = messageSource;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existeCorreo(String correo) {
        return usuarioRepository.existsByCorreo(correo);
    }

    @Override
    @Transactional
    public Model crearUsuario(Model model, Usuario usuario) {
        String token = demeToken();
        usuario.setIdUsuario(null);
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(false);
        usuario.setTokenActivacion(token);

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException("No existe el rol CLIENTE."));
        usuario.getRoles().add(rolCliente);
        usuarioRepository.save(usuario);

        String enlace = servidor + "/registro/activacion/" + token;
        System.out.println("Enlace de activación para " + usuario.getUsername() + ": " + enlace);
        String mensaje;
        try {
            enviaCorreoActivar(usuario, enlace);
            mensaje = String.format(getMensaje("registro.mensaje.activacion.ok"), usuario.getCorreo());
        } catch (MessagingException | MailException e) {
            System.out.println("No se pudo enviar el correo: " + e.getMessage());
            mensaje = String.format(getMensaje("registro.mensaje.correo.error"), usuario.getCorreo());
        }
        model.addAttribute("titulo", getMensaje("registro.activar"));
        model.addAttribute("mensaje", mensaje);
        return model;
    }

    @Override
    @Transactional
    public Model activar(Model model, String token) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByTokenActivacion(token);
        model.addAttribute("titulo", getMensaje("registro.activar"));
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setActivo(true);
            usuario.setTokenActivacion(null);
            usuarioRepository.save(usuario);
            model.addAttribute("activado", true);
            model.addAttribute("mensaje", String.format(getMensaje("registro.activar.ok"), usuario.getUsername()));
        } else {
            model.addAttribute("activado", false);
            model.addAttribute("mensaje", getMensaje("registro.activar.error"));
        }
        return model;
    }

    private String demeToken() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private void enviaCorreoActivar(Usuario usuario, String enlace) throws MessagingException {
        String mensaje = getMensaje("registro.correo.activar");
        mensaje = String.format(mensaje, usuario.getNombre(), usuario.getApellidos(), enlace);
        String asunto = getMensaje("registro.mensaje.activacion");
        correoService.enviarCorreoHtml(usuario.getCorreo(), asunto, mensaje);
    }

    private String getMensaje(String clave) {
        return messageSource.getMessage(clave, null, Locale.getDefault());
    }
}
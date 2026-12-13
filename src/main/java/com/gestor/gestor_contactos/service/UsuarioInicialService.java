package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.model.Usuario;
import com.gestor.gestor_contactos.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioInicialService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUser;
    private final String adminPassword;

    public UsuarioInicialService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_USER:}") String adminUser,
            @Value("${ADMIN_PASSWORD:}") String adminPassword
    ) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUser = adminUser;
        this.adminPassword = adminPassword;
    }

    public void crearUsuarioInicialSiEsNecesario() {
        if (usuarioRepository.count() > 0) {
            return;
        }
        if (adminUser.isBlank() || adminPassword.isBlank()) {
            throw new IllegalStateException(
                    "ADMIN_USER y ADMIN_PASSWORD deben estar configurados para crear el usuario inicial."
            );
        }

        usuarioRepository.save(new Usuario(
                adminUser.trim(),
                passwordEncoder.encode(adminPassword),
                true
        ));
    }
}

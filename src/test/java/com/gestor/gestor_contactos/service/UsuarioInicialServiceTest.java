package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.model.Usuario;
import com.gestor.gestor_contactos.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UsuarioInicialServiceTest {

    private UsuarioRepository usuarioRepository;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        when(passwordEncoder.encode("contrasena-falsa")).thenReturn("hash-bcrypt-falso");
    }

    @Test
    void creaUsuarioActivoConContrasenaCodificadaSiNoHayUsuarios() {
        when(usuarioRepository.count()).thenReturn(0L);
        UsuarioInicialService service = new UsuarioInicialService(
                usuarioRepository, passwordEncoder, "admin-falso", "contrasena-falsa"
        );

        service.crearUsuarioInicialSiEsNecesario();

        verify(passwordEncoder).encode("contrasena-falsa");
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void noModificaUsuariosExistentes() {
        when(usuarioRepository.count()).thenReturn(1L);
        UsuarioInicialService service = new UsuarioInicialService(
                usuarioRepository, passwordEncoder, "", ""
        );

        service.crearUsuarioInicialSiEsNecesario();

        verify(usuarioRepository, never()).save(any(Usuario.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void fallaExplicitamenteSiFaltanCredencialesYNoHayUsuarios() {
        when(usuarioRepository.count()).thenReturn(0L);
        UsuarioInicialService service = new UsuarioInicialService(
                usuarioRepository, passwordEncoder, "", ""
        );

        assertThrows(IllegalStateException.class, service::crearUsuarioInicialSiEsNecesario);
        verify(usuarioRepository, never()).save(any(Usuario.class));
    }
}

package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.model.Usuario;
import com.gestor.gestor_contactos.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UsuarioUserDetailsServiceTest {

    private UsuarioRepository usuarioRepository;
    private UsuarioUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        userDetailsService = new UsuarioUserDetailsService(usuarioRepository);
    }

    @Test
    void cargaUsuarioActivoDesdeElRepositorio() {
        when(usuarioRepository.findByUsername("ana"))
                .thenReturn(Optional.of(new Usuario("ana", "$2a$hash", true)));

        UserDetails usuario = userDetailsService.loadUserByUsername("ana");

        assertEquals("ana", usuario.getUsername());
        assertEquals("$2a$hash", usuario.getPassword());
        assertTrue(usuario.isEnabled());
        assertTrue(usuario.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void deshabilitaUsuariosInactivos() {
        when(usuarioRepository.findByUsername("inactivo"))
                .thenReturn(Optional.of(new Usuario("inactivo", "$2a$hash", false)));

        assertFalse(userDetailsService.loadUserByUsername("inactivo").isEnabled());
    }

    @Test
    void rechazaUsernameDesconocidoConExcepcionGenerica() {
        when(usuarioRepository.findByUsername("desconocido")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername("desconocido")
        );

        assertEquals("Credenciales inválidas.", exception.getMessage());
    }
}

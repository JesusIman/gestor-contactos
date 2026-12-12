package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.dto.ContactoDTO;
import com.gestor.gestor_contactos.exception.ContactoException;
import com.gestor.gestor_contactos.model.Contacto;
import com.gestor.gestor_contactos.repository.ContactoRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ContactoServiceTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private ContactoRepository contactoRepository;
    private ContactoService contactoService;

    @BeforeEach
    void setUp() {
        contactoRepository = mock(ContactoRepository.class);
        contactoService = new ContactoService(contactoRepository, validator);
        when(contactoRepository.save(any(Contacto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void creaContactoNormalizandoTelefonosCorreosYNombres() {
        ContactoDTO dto = new ContactoDTO(
                "  Ana  ",
                "  Ejemplo ",
                "12345678",
                Set.of("+51912345678"),
                Set.of("ANA@EXAMPLE.COM"),
                "foto-aleatoria.jpg"
        );

        Contacto contacto = contactoService.crearContacto(dto);

        assertEquals("Ana", contacto.getNombres());
        assertEquals("Ejemplo", contacto.getApellidos());
        assertEquals(Set.of("912345678"), contacto.getTelefonos());
        assertEquals(Set.of("ana@example.com"), contacto.getCorreos());
        assertEquals("foto-aleatoria.jpg", contacto.getFoto());
        verify(contactoRepository).save(contacto);
    }

    @Test
    void rechazaDniExistente() {
        when(contactoRepository.existsByDni("12345678")).thenReturn(true);

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(contactoValido()));

        verify(contactoRepository, never()).save(any(Contacto.class));
    }

    @Test
    void rechazaDniQueNoTieneOchoDigitos() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "1234", Set.of("912345678"), Set.of(), null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(dto));
        verify(contactoRepository, never()).existsByDni(any());
    }

    @Test
    void rechazaTelefonoQueNoEsCelularPeruano() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("812345678"), Set.of(), null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(dto));
    }

    @Test
    void rechazaMasDeDosTelefonos() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678",
                Set.of("912345678", "923456789", "934567890"),
                Set.of(), null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(dto));
    }

    @Test
    void rechazaCorreosInvalidosYMasDeCinco() {
        ContactoDTO correoInvalido = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of("no-es-correo"), null
        );
        ContactoDTO demasiadosCorreos = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"),
                Set.of("a@example.com", "b@example.com", "c@example.com",
                        "d@example.com", "e@example.com", "f@example.com"),
                null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(correoInvalido));
        assertThrows(ContactoException.class, () -> contactoService.crearContacto(demasiadosCorreos));
    }

    @Test
    void rechazaContactoSinTelefonoNiCorreo() {
        ContactoDTO dto = new ContactoDTO("Ana", "Ejemplo", "12345678", Set.of(), Set.of(), null);

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );

        assertTrue(exception.getMessage().contains("no son válidos"));
    }

    @Test
    void rechazaTelefonosDuplicadosAlNormalizarPrefijo() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678",
                Set.of("912345678", "+51912345678"),
                Set.of(), null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(dto));
    }

    @Test
    void rechazaCorreosDuplicadosAlNormalizarMayusculas() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"),
                Set.of("ana@example.com", "ANA@example.com"), null
        );

        assertThrows(ContactoException.class, () -> contactoService.crearContacto(dto));
    }

    private ContactoDTO contactoValido() {
        return new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of(), null
        );
    }
}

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
                Set.of("ANA@EXAMPLE.COM")
        );

        Contacto contacto = contactoService.crearContacto(dto);

        assertEquals("Ana", contacto.getNombres());
        assertEquals("Ejemplo", contacto.getApellidos());
        assertEquals(Set.of("912345678"), contacto.getTelefonos());
        assertEquals(Set.of("ana@example.com"), contacto.getCorreos());
        assertEquals(null, contacto.getFoto());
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
                "Ana", "Ejemplo", "1234", Set.of("912345678"), Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );
        assertTrue(exception.getMessage().contains("DNI debe tener 8 dígitos"));
        verify(contactoRepository, never()).existsByDni(any());
    }

    @Test
    void rechazaTelefonoQueNoEsCelularPeruano() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("812345678"), Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );
        assertTrue(exception.getMessage().contains("celular peruano"));
    }

    @Test
    void rechazaMasDeDosTelefonos() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678",
                Set.of("912345678", "923456789", "934567890"),
                Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );
        assertTrue(exception.getMessage().contains("como máximo 2 teléfonos"));
    }

    @Test
    void rechazaCorreosInvalidosYMasDeDos() {
        ContactoDTO correoInvalido = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of("no-es-correo")
        );
        ContactoDTO demasiadosCorreos = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"),
                Set.of("a@example.com", "b@example.com", "c@example.com")
        );

        ContactoException formatoInvalido = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(correoInvalido)
        );
        ContactoException superaMaximo = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(demasiadosCorreos)
        );
        assertTrue(formatoInvalido.getMessage().contains("formato válido"));
        assertTrue(superaMaximo.getMessage().contains("como máximo 2 correos"));
    }

    @Test
    void rechazaContactoSinTelefonoNiCorreo() {
        ContactoDTO dto = new ContactoDTO("Ana", "Ejemplo", "12345678", Set.of(), Set.of());

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );

        assertTrue(exception.getMessage().contains("al menos un teléfono o un correo"));
    }

    @Test
    void rechazaTelefonosDuplicadosAlNormalizarPrefijo() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678",
                Set.of("912345678", "+51912345678"),
                Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );
        assertTrue(exception.getMessage().contains("teléfonos repetidos"));
    }

    @Test
    void rechazaCorreosDuplicadosAlNormalizarMayusculas() {
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"),
                Set.of("ana@example.com", "ANA@example.com")
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.crearContacto(dto)
        );
        assertTrue(exception.getMessage().contains("correos repetidos"));
    }

    private ContactoDTO contactoValido() {
        return new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of()
        );
    }
}

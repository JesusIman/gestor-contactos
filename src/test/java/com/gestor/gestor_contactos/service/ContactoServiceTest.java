package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.dto.ContactoDTO;
import com.gestor.gestor_contactos.exception.ContactoException;
import com.gestor.gestor_contactos.model.Contacto;
import com.gestor.gestor_contactos.repository.ContactoRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Set;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doThrow;

class ContactoServiceTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private ContactoRepository contactoRepository;
    private FotoService fotoService;
    private ContactoService contactoService;

    @BeforeEach
    void setUp() {
        contactoRepository = mock(ContactoRepository.class);
        fotoService = mock(FotoService.class);
        contactoService = new ContactoService(contactoRepository, validator, fotoService);
        when(contactoRepository.save(any(Contacto.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(fotoService.guardar(any())).thenReturn(null);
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
    void creaContactoConFoto() {
        when(fotoService.guardar(any())).thenReturn("foto-nueva.jpg");

        Contacto contacto = contactoService.crearContacto(
                contactoValido(), List.of("912345678"), List.of(),
                new MockMultipartFile("foto", "foto.jpg", "image/jpeg", new byte[]{1})
        );

        assertEquals("foto-nueva.jpg", contacto.getFoto());
        verify(contactoRepository).save(contacto);
    }

    @Test
    void creaContactoSinFoto() {
        Contacto contacto = contactoService.crearContacto(contactoValido());

        assertEquals(null, contacto.getFoto());
        verify(fotoService).guardar(null);
    }

    @Test
    void eliminaFotoNuevaSiFallaElGuardadoDelContacto() {
        when(fotoService.guardar(any())).thenReturn("foto-nueva.jpg");
        doThrow(new IllegalStateException("fallo al guardar"))
                .when(contactoRepository).save(any(Contacto.class));

        assertThrows(IllegalStateException.class, () -> contactoService.crearContacto(
                contactoValido(), List.of("912345678"), List.of(),
                new MockMultipartFile("foto", "foto.jpg", "image/jpeg", new byte[]{1})
        ));

        verify(fotoService).eliminar("foto-nueva.jpg");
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

    @Test
    void buscaContactosPorTextoParcial() {
        List<Contacto> esperados = List.of(contactoExistente());
        when(contactoRepository
                .findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCaseOrDniContainingIgnoreCase(
                        "ana", "ana", "ana"
                ))
                .thenReturn(esperados);

        assertEquals(esperados, contactoService.buscarContactos(" ana "));
    }

    @Test
    void listaContactosOrdenadosPorNombresYApellidos() {
        List<Contacto> esperados = List.of(contactoExistente());
        when(contactoRepository.findAll(any(Sort.class)))
                .thenReturn(esperados);

        assertEquals(esperados, contactoService.listarContactos());
    }

    @Test
    void rechazaTextoDeBusquedaDemasiadoLargo() {
        assertThrows(ContactoException.class, () -> contactoService.buscarContactos("a".repeat(101)));

        verifyNoInteractions(contactoRepository);
    }

    @Test
    void obtieneContactoPorIdYFallaSiNoExiste() {
        Contacto contacto = contactoExistente();
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        when(contactoRepository.findById(2L)).thenReturn(Optional.empty());

        assertEquals(contacto, contactoService.obtenerPorId(1L));
        assertThrows(ContactoException.class, () -> contactoService.obtenerPorId(2L));
    }

    @Test
    void actualizarPermiteConservarElDniDelPropioContacto() {
        Contacto contacto = contactoExistente();
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        when(contactoRepository.existsByDniAndIdNot("12345678", 1L)).thenReturn(false);

        Contacto actualizado = contactoService.actualizarContacto(
                1L,
                new ContactoDTO("  Ana Nueva ", "Ejemplo", "12345678", Set.of("912345678"), Set.of())
        );

        assertEquals("Ana Nueva", actualizado.getNombres());
        assertEquals("12345678", actualizado.getDni());
        verify(contactoRepository).save(contacto);
    }

    @Test
    void reemplazaFotoAlEditarYEliminaLaAnterior() {
        Contacto contacto = contactoConFoto("foto-anterior.jpg");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        when(contactoRepository.existsByDniAndIdNot("12345678", 1L)).thenReturn(false);
        when(fotoService.guardar(any())).thenReturn("foto-nueva.jpg");

        Contacto actualizado = contactoService.actualizarContacto(
                1L,
                contactoValido(),
                List.of("912345678"),
                List.of(),
                new MockMultipartFile("foto", "nueva.jpg", "image/jpeg", new byte[]{1})
        );

        assertEquals("foto-nueva.jpg", actualizado.getFoto());
        verify(fotoService).eliminar("foto-anterior.jpg");
    }

    @Test
    void conservaFotoAlEditarSinArchivoNuevo() {
        Contacto contacto = contactoConFoto("foto-actual.jpg");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));
        when(contactoRepository.existsByDniAndIdNot("12345678", 1L)).thenReturn(false);

        Contacto actualizado = contactoService.actualizarContacto(
                1L, contactoValido(), List.of("912345678"), List.of(), null
        );

        assertEquals("foto-actual.jpg", actualizado.getFoto());
        verify(fotoService, never()).eliminar(any());
    }

    @Test
    void rechazaDniDeOtroContactoAlEditar() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoExistente()));
        when(contactoRepository.existsByDniAndIdNot("87654321", 1L)).thenReturn(true);
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "87654321", Set.of("912345678"), Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.actualizarContacto(1L, dto)
        );

        assertTrue(exception.getMessage().contains("Ya existe"));
        verify(contactoRepository, never()).save(any(Contacto.class));
    }

    @Test
    void rechazaCamposInvalidosAlEditar() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoExistente()));
        ContactoDTO dto = new ContactoDTO(" ", "Ejemplo", "12345678", Set.of("912345678"), Set.of());

        assertThrows(ContactoException.class, () -> contactoService.actualizarContacto(1L, dto));

        verify(contactoRepository, never()).save(any(Contacto.class));
        verify(contactoRepository, never()).existsByDniAndIdNot(any(), any());
    }

    @Test
    void rechazaTelefonosDuplicadosExactosEnFormulario() {
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contactoExistente()));
        ContactoDTO dto = new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of()
        );

        ContactoException exception = assertThrows(
                ContactoException.class,
                () -> contactoService.actualizarContacto(
                        1L, dto, List.of("912345678", "912345678"), List.of()
                )
        );

        assertTrue(exception.getMessage().contains("teléfonos repetidos"));
        verify(contactoRepository, never()).save(any(Contacto.class));
    }

    @Test
    void eliminaContactoExistente() {
        Contacto contacto = contactoConFoto("foto-actual.jpg");
        when(contactoRepository.findById(1L)).thenReturn(Optional.of(contacto));

        contactoService.eliminarContacto(1L);

        verify(contactoRepository).delete(contacto);
        verify(fotoService).eliminar("foto-actual.jpg");
    }

    private ContactoDTO contactoValido() {
        return new ContactoDTO(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of()
        );
    }

    private Contacto contactoExistente() {
        return new Contacto("Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of(), null);
    }

    private Contacto contactoConFoto(String nombreFoto) {
        return new Contacto("Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of(), nombreFoto);
    }
}

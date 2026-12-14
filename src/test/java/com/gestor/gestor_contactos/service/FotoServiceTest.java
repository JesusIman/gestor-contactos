package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.exception.ContactoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FotoServiceTest {

    private static final byte[] FIRMA_PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    @TempDir
    Path directorioFotos;

    private FotoService fotoService;

    @BeforeEach
    void setUp() {
        fotoService = new FotoService(directorioFotos.toString());
    }

    @Test
    void guardaPngValidoConNombreAleatorioYLoCarga() throws IOException {
        byte[] contenido = FIRMA_PNG.clone();

        String nombre = fotoService.guardar(archivo("foto-original.png", "image/jpeg", contenido));
        Resource recurso = fotoService.cargar(nombre);

        assertTrue(nombre.matches("[0-9a-f-]{36}\\.png"));
        assertArrayEquals(contenido, Files.readAllBytes(recurso.getFile().toPath()));
    }

    @Test
    void guardaJpgValidoConExtensionDetectada() throws IOException {
        byte[] contenido = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0x00};

        String nombre = fotoService.guardar(archivo("foto.jpg", "image/png", contenido));

        assertTrue(nombre.matches("[0-9a-f-]{36}\\.jpg"));
        assertArrayEquals(contenido, Files.readAllBytes(directorioFotos.resolve(nombre)));
    }

    @Test
    void rechazaArchivoDeTextoAunqueTengaExtensionJpg() {
        MockMultipartFile archivo = archivo("foto.jpg", "image/jpeg", "texto".getBytes());

        assertThrows(ContactoException.class, () -> fotoService.guardar(archivo));
    }

    @Test
    void rechazaArchivoMayorA2Mb() {
        byte[] contenido = new byte[2 * 1024 * 1024 + 1];
        System.arraycopy(FIRMA_PNG, 0, contenido, 0, FIRMA_PNG.length);

        assertThrows(ContactoException.class,
                () -> fotoService.guardar(archivo("foto.png", "image/png", contenido)));
    }

    @Test
    void rechazaTipoNoPermitido() {
        byte[] firmaGif = {'G', 'I', 'F', '8', '9', 'a'};

        assertThrows(ContactoException.class,
                () -> fotoService.guardar(archivo("foto.gif", "image/gif", firmaGif)));
    }

    @Test
    void rechazaNombreOriginalConRuta() {
        assertThrows(ContactoException.class,
                () -> fotoService.guardar(archivo("../foto.jpg", "image/jpeg", FIRMA_PNG)));
    }

    @Test
    void eliminarArchivoInexistenteNoFalla() {
        fotoService.eliminar("no-existe.jpg");
    }

    @Test
    void archivoNuloOVacioNoSeGuarda() {
        assertNull(fotoService.guardar(null));
        assertNull(fotoService.guardar(archivo("vacio.png", "image/png", new byte[0])));
        assertFalse(Files.exists(directorioFotos.resolve("vacio.png")));
    }

    private MockMultipartFile archivo(String nombre, String tipo, byte[] contenido) {
        return new MockMultipartFile("foto", nombre, tipo, contenido);
    }
}

package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.exception.ContactoException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class FotoService {

    private static final int TAMANO_MAXIMO = 2 * 1024 * 1024;
    private static final byte[] FIRMA_PNG = {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
    };

    private final Path directorioFotos;

    public FotoService(@Value("${app.fotos.dir}") String directorioFotos) {
        this.directorioFotos = normalizarDirectorio(directorioFotos);
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return null;
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ContactoException("La foto no puede superar los 2 MB.");
        }
        validarNombreOriginal(archivo.getOriginalFilename());

        byte[] contenido;
        try (var entrada = archivo.getInputStream()) {
            contenido = entrada.readNBytes(TAMANO_MAXIMO + 1);
        } catch (IOException excepcion) {
            throw new ContactoException("No se pudo leer la foto.");
        }
        if (contenido.length == 0) {
            return null;
        }
        if (contenido.length > TAMANO_MAXIMO) {
            throw new ContactoException("La foto no puede superar los 2 MB.");
        }

        String extension = detectarExtension(contenido);
        String nombreGenerado = UUID.randomUUID() + extension;
        Path rutaArchivo = resolverRutaSegura(nombreGenerado);

        try {
            Files.createDirectories(directorioFotos);
            Files.write(rutaArchivo, contenido, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return nombreGenerado;
        } catch (IOException | SecurityException excepcion) {
            throw new ContactoException("No se pudo guardar la foto.");
        }
    }

    public void eliminar(String nombre) {
        if (nombre == null) {
            return;
        }
        Path rutaArchivo = resolverRutaSegura(nombre);
        try {
            if (!Files.exists(rutaArchivo)) {
                return;
            }
            if (Files.isSymbolicLink(rutaArchivo) || !Files.isRegularFile(rutaArchivo)) {
                throw new ContactoException("La ruta de la foto no es válida.");
            }
            Files.deleteIfExists(rutaArchivo);
        } catch (IOException | SecurityException excepcion) {
            throw new ContactoException("No se pudo eliminar la foto.");
        }
    }

    public Resource cargar(String nombre) {
        Path rutaArchivo = resolverRutaSegura(nombre);
        try {
            if (Files.isSymbolicLink(rutaArchivo) || !Files.isRegularFile(rutaArchivo)) {
                throw new ContactoException("No se encontró la foto solicitada.");
            }
            return new FileSystemResource(rutaArchivo);
        } catch (SecurityException excepcion) {
            throw new ContactoException("No se pudo acceder a la foto.");
        }
    }

    private Path normalizarDirectorio(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new ContactoException("La carpeta de fotos no está configurada.");
        }
        try {
            return Path.of(ruta).toAbsolutePath().normalize();
        } catch (InvalidPathException | SecurityException excepcion) {
            throw new ContactoException("La carpeta de fotos configurada no es válida.");
        }
    }

    private void validarNombreOriginal(String nombreOriginal) {
        if (nombreOriginal != null
                && (nombreOriginal.contains("/") || nombreOriginal.contains("\\")
                || nombreOriginal.equals(".."))) {
            throw new ContactoException("El nombre de archivo de la foto no es válido.");
        }
    }

    private String detectarExtension(byte[] contenido) {
        if (contenido.length >= 3
                && contenido[0] == (byte) 0xFF
                && contenido[1] == (byte) 0xD8
                && contenido[2] == (byte) 0xFF) {
            return ".jpg";
        }
        if (contenido.length >= FIRMA_PNG.length && empiezaConFirmaPng(contenido)) {
            return ".png";
        }
        throw new ContactoException("La foto debe ser un archivo JPG o PNG válido.");
    }

    private boolean empiezaConFirmaPng(byte[] contenido) {
        for (int indice = 0; indice < FIRMA_PNG.length; indice++) {
            if (contenido[indice] != FIRMA_PNG[indice]) {
                return false;
            }
        }
        return true;
    }

    private Path resolverRutaSegura(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ContactoException("El nombre de la foto no es válido.");
        }

        try {
            Path rutaArchivo = directorioFotos.resolve(nombre).normalize();
            if (!rutaArchivo.startsWith(directorioFotos) || !directorioFotos.equals(rutaArchivo.getParent())) {
                throw new ContactoException("La ruta de la foto no es válida.");
            }
            return rutaArchivo;
        } catch (InvalidPathException excepcion) {
            throw new ContactoException("El nombre de la foto no es válido.");
        }
    }
}

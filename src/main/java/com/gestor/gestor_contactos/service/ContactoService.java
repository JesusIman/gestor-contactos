package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.dto.ContactoDTO;
import com.gestor.gestor_contactos.exception.ContactoException;
import com.gestor.gestor_contactos.model.Contacto;
import com.gestor.gestor_contactos.repository.ContactoRepository;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Locale;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Sort;
import java.util.stream.Collectors;

@Service
public class ContactoService {

    private final ContactoRepository contactoRepository;
    private final Validator validator;
    private final FotoService fotoService;

    public ContactoService(
            ContactoRepository contactoRepository,
            Validator validator,
            FotoService fotoService
    ) {
        this.contactoRepository = contactoRepository;
        this.validator = validator;
        this.fotoService = fotoService;
    }

    public Contacto crearContacto(ContactoDTO dto) {
        return crearContacto(dto, valores(dto == null ? null : dto.telefonos()),
                valores(dto == null ? null : dto.correos()), null);
    }

    public Contacto crearContacto(
            ContactoDTO dto,
            Collection<String> telefonosIngresados,
            Collection<String> correosIngresados
    ) {
        return crearContacto(dto, telefonosIngresados, correosIngresados, null);
    }

    public Contacto crearContacto(
            ContactoDTO dto,
            Collection<String> telefonosIngresados,
            Collection<String> correosIngresados,
            MultipartFile archivoFoto
    ) {
        validarContacto(dto);
        validarColeccionesIngresadas(telefonosIngresados, correosIngresados);

        if (contactoRepository.existsByDni(dto.dni())) {
            throw new ContactoException("Ya existe un contacto con ese DNI.");
        }

        Set<String> telefonos = normalizarTelefonos(dto.telefonos());
        Set<String> correos = normalizarCorreos(dto.correos());
        validarDuplicados(telefonosIngresados, normalizarTelefonos(telefonosIngresados), "teléfonos");
        validarDuplicados(correosIngresados, normalizarCorreos(correosIngresados), "correos");

        Contacto contacto = new Contacto(
                dto.nombres().trim(),
                dto.apellidos().trim(),
                dto.dni(),
                telefonos,
                correos,
                null
        );
        String nombreFoto = fotoService.guardar(archivoFoto);
        contacto.cambiarFoto(nombreFoto);
        try {
            return contactoRepository.save(contacto);
        } catch (RuntimeException excepcion) {
            eliminarFotoTrasFallo(nombreFoto, excepcion);
            throw excepcion;
        }
    }

    public List<Contacto> listarContactos() {
        return contactoRepository.findAll(Sort.by("nombres", "apellidos"));
    }

    public List<Contacto> buscarContactos(String texto) {
        if (texto == null || texto.isBlank()) {
            return listarContactos();
        }
        String consulta = texto.trim();
        if (consulta.length() > 100) {
            throw new ContactoException("La búsqueda no puede superar 100 caracteres.");
        }
        return contactoRepository
                .findByNombresContainingIgnoreCaseOrApellidosContainingIgnoreCaseOrDniContainingIgnoreCase(
                        consulta, consulta, consulta
                );
    }

    public Contacto obtenerPorId(Long id) {
        return contactoRepository.findById(id)
                .orElseThrow(() -> new ContactoException("No se encontró el contacto solicitado."));
    }

    public Contacto actualizarContacto(Long id, ContactoDTO dto) {
        return actualizarContacto(id, dto, valores(dto == null ? null : dto.telefonos()),
                valores(dto == null ? null : dto.correos()), null);
    }

    public Contacto actualizarContacto(
            Long id,
            ContactoDTO dto,
            Collection<String> telefonosIngresados,
            Collection<String> correosIngresados
    ) {
        return actualizarContacto(id, dto, telefonosIngresados, correosIngresados, null);
    }

    public Contacto actualizarContacto(
            Long id,
            ContactoDTO dto,
            Collection<String> telefonosIngresados,
            Collection<String> correosIngresados,
            MultipartFile archivoFoto
    ) {
        Contacto contacto = obtenerPorId(id);
        validarContacto(dto);
        validarColeccionesIngresadas(telefonosIngresados, correosIngresados);

        if (contactoRepository.existsByDniAndIdNot(dto.dni(), id)) {
            throw new ContactoException("Ya existe un contacto con ese DNI.");
        }

        Set<String> telefonos = normalizarTelefonos(dto.telefonos());
        Set<String> correos = normalizarCorreos(dto.correos());
        validarDuplicados(telefonosIngresados, normalizarTelefonos(telefonosIngresados), "teléfonos");
        validarDuplicados(correosIngresados, normalizarCorreos(correosIngresados), "correos");

        String fotoAnterior = contacto.getFoto();
        String fotoNueva = fotoService.guardar(archivoFoto);
        contacto.actualizarDatos(
                dto.nombres().trim(),
                dto.apellidos().trim(),
                dto.dni(),
                telefonos,
                correos
        );
        if (fotoNueva != null) {
            contacto.cambiarFoto(fotoNueva);
        }
        Contacto actualizado;
        try {
            actualizado = contactoRepository.save(contacto);
        } catch (RuntimeException excepcion) {
            contacto.cambiarFoto(fotoAnterior);
            eliminarFotoTrasFallo(fotoNueva, excepcion);
            throw excepcion;
        }
        if (fotoNueva != null && fotoAnterior != null) {
            fotoService.eliminar(fotoAnterior);
        }
        return actualizado;
    }

    public void eliminarContacto(Long id) {
        Contacto contacto = obtenerPorId(id);
        contactoRepository.delete(contacto);
        fotoService.eliminar(contacto.getFoto());
    }

    private void eliminarFotoTrasFallo(String nombreFoto, RuntimeException excepcion) {
        if (nombreFoto == null) {
            return;
        }
        try {
            fotoService.eliminar(nombreFoto);
        } catch (RuntimeException errorAlEliminar) {
            excepcion.addSuppressed(errorAlEliminar);
        }
    }

    private void validarContacto(ContactoDTO dto) {
        if (dto == null) {
            throw new ContactoException("Los datos del contacto no pueden ser nulos.");
        }

        Set<String> errores = validator.validate(dto).stream()
                .map(violacion -> violacion.getMessage())
                .collect(Collectors.toSet());
        if (!errores.isEmpty()) {
            throw new ContactoException(String.join(" ", errores));
        }
    }

    private void validarColeccionesIngresadas(
            Collection<String> telefonos,
            Collection<String> correos
    ) {
        if (telefonos.size() > 2) {
            throw new ContactoException("Un contacto puede tener como máximo 2 teléfonos.");
        }
        if (correos.size() > 2) {
            throw new ContactoException("Un contacto puede tener como máximo 2 correos.");
        }
    }

    private void validarDuplicados(Collection<String> valores, Set<String> normalizados, String tipo) {
        if (valores != null && normalizados.size() != valores.size()) {
            throw new ContactoException("El contacto no puede tener " + tipo + " repetidos.");
        }
    }

    private Collection<String> valores(Set<String> valores) {
        return valores == null ? Collections.emptySet() : valores;
    }

    private Set<String> normalizarTelefonos(Set<String> telefonos) {
        if (telefonos == null) {
            return Set.of();
        }
        return telefonos.stream()
                .map(telefono -> telefono.startsWith("+51") ? telefono.substring(3) : telefono)
                .collect(Collectors.toSet());
    }

    private Set<String> normalizarTelefonos(Collection<String> telefonos) {
        return telefonos.stream()
                .map(telefono -> telefono.startsWith("+51") ? telefono.substring(3) : telefono)
                .collect(Collectors.toSet());
    }

    private Set<String> normalizarCorreos(Set<String> correos) {
        if (correos == null) {
            return Set.of();
        }
        return correos.stream()
                .map(correo -> correo.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }

    private Set<String> normalizarCorreos(Collection<String> correos) {
        return correos.stream()
                .map(correo -> correo.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}

package com.gestor.gestor_contactos.service;

import com.gestor.gestor_contactos.dto.ContactoDTO;
import com.gestor.gestor_contactos.exception.ContactoException;
import com.gestor.gestor_contactos.model.Contacto;
import com.gestor.gestor_contactos.repository.ContactoRepository;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ContactoService {

    private final ContactoRepository contactoRepository;
    private final Validator validator;

    public ContactoService(ContactoRepository contactoRepository, Validator validator) {
        this.contactoRepository = contactoRepository;
        this.validator = validator;
    }

    public Contacto crearContacto(ContactoDTO dto) {
        if (dto == null) {
            throw new ContactoException("Los datos del contacto no pueden ser nulos.");
        }

        Set<String> errores = validator.validate(dto).stream()
                .map(violacion -> violacion.getMessage())
                .collect(Collectors.toSet());
        if (!errores.isEmpty()) {
            throw new ContactoException(String.join(" ", errores));
        }

        if (contactoRepository.existsByDni(dto.dni())) {
            throw new ContactoException("Ya existe un contacto con ese DNI.");
        }

        Set<String> telefonos = normalizarTelefonos(dto.telefonos());
        Set<String> correos = normalizarCorreos(dto.correos());

        if (dto.telefonos() != null && telefonos.size() != dto.telefonos().size()) {
            throw new ContactoException("El contacto no puede tener teléfonos repetidos.");
        }
        if (dto.correos() != null && correos.size() != dto.correos().size()) {
            throw new ContactoException("El contacto no puede tener correos repetidos.");
        }

        Contacto contacto = new Contacto(
                dto.nombres().trim(),
                dto.apellidos().trim(),
                dto.dni(),
                telefonos,
                correos,
                null
        );
        return contactoRepository.save(contacto);
    }

    private Set<String> normalizarTelefonos(Set<String> telefonos) {
        if (telefonos == null) {
            return Set.of();
        }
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
}

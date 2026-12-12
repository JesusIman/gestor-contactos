package com.gestor.gestor_contactos.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ContactoDTO(
        @NotBlank(message = "Los nombres son obligatorios.")
        @Size(max = 100, message = "Los nombres no pueden superar 100 caracteres.")
        String nombres,

        @NotBlank(message = "Los apellidos son obligatorios.")
        @Size(max = 100, message = "Los apellidos no pueden superar 100 caracteres.")
        String apellidos,

        @NotBlank(message = "El DNI es obligatorio.")
        @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos.")
        String dni,

        @Size(max = 2, message = "Un contacto puede tener como máximo 2 teléfonos.")
        Set<@NotBlank(message = "El teléfono no puede estar vacío.")
                @Pattern(regexp = "(?:\\+51)?9\\d{8}", message = "El teléfono debe ser celular peruano de 9 dígitos, con prefijo +51 opcional.")
                String> telefonos,

        @Size(max = 5, message = "Un contacto puede tener como máximo 5 correos.")
        Set<@NotBlank(message = "El correo no puede estar vacío.")
                @Email(message = "El correo no tiene un formato válido.")
                String> correos,

        @Size(max = 255, message = "La referencia de la foto no puede superar 255 caracteres.")
        String foto
) {

    @AssertTrue(message = "El contacto debe tener al menos un teléfono o un correo.")
    public boolean isContactMethodProvided() {
        return (telefonos != null && !telefonos.isEmpty())
                || (correos != null && !correos.isEmpty());
    }
}

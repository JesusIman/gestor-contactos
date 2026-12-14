package com.gestor.gestor_contactos.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContactoTest {

    @Test
    void cambiaFotoExistente() {
        Contacto contacto = new Contacto(
                "Ana", "Ejemplo", "12345678", Set.of("912345678"), Set.of(), "foto-anterior.jpg"
        );

        contacto.cambiarFoto("foto-nueva.jpg");

        assertEquals("foto-nueva.jpg", contacto.getFoto());
    }
}

package com.gestor.gestor_contactos.repository;

import com.gestor.gestor_contactos.model.Contacto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<Contacto, Long> {

    boolean existsByDni(String dni);
}

package com.gestor.gestor_contactos.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "contactos")
public class Contacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, length = 8, unique = true)
    private String dni;

    @ElementCollection
    @CollectionTable(name = "contacto_telefonos", joinColumns = @JoinColumn(name = "contacto_id"))
    @Column(name = "telefono", nullable = false, length = 9)
    private Set<String> telefonos = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "contacto_correos", joinColumns = @JoinColumn(name = "contacto_id"))
    @Column(name = "correo", nullable = false, length = 254)
    private Set<String> correos = new HashSet<>();

    @Column(length = 255)
    private String foto;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    protected Contacto() {
    }

    public Contacto(
            String nombres,
            String apellidos,
            String dni,
            Set<String> telefonos,
            Set<String> correos,
            String foto
    ) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.telefonos = new HashSet<>(telefonos);
        this.correos = new HashSet<>(correos);
        this.foto = foto;
    }

    @PrePersist
    void asignarFechaCreacion() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getNombres() {
        return nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void actualizarDatos(
            String nombres,
            String apellidos,
            String dni,
            Set<String> telefonos,
            Set<String> correos
    ) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.dni = dni;
        this.telefonos = new HashSet<>(telefonos);
        this.correos = new HashSet<>(correos);
    }

    public Set<String> getTelefonos() {
        return Set.copyOf(telefonos);
    }

    public Set<String> getCorreos() {
        return Set.copyOf(correos);
    }

    public String getFoto() {
        return foto;
    }

    public void cambiarFoto(String foto) {
        this.foto = foto;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}

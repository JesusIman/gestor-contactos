package com.gestor.gestor_contactos.dto;

import com.gestor.gestor_contactos.model.Contacto;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class ContactoFormulario {

    private String nombres = "";
    private String apellidos = "";
    private String dni = "";
    private String telefono1 = "";
    private String telefono2 = "";
    private String correo1 = "";
    private String correo2 = "";
    private MultipartFile foto;

    public static ContactoFormulario desde(Contacto contacto) {
        ContactoFormulario formulario = new ContactoFormulario();
        formulario.setNombres(contacto.getNombres());
        formulario.setApellidos(contacto.getApellidos());
        formulario.setDni(contacto.getDni());
        List<String> telefonos = new ArrayList<>(contacto.getTelefonos());
        List<String> correos = new ArrayList<>(contacto.getCorreos());
        if (!telefonos.isEmpty()) {
            formulario.setTelefono1(telefonos.get(0));
        }
        if (telefonos.size() > 1) {
            formulario.setTelefono2(telefonos.get(1));
        }
        if (!correos.isEmpty()) {
            formulario.setCorreo1(correos.get(0));
        }
        if (correos.size() > 1) {
            formulario.setCorreo2(correos.get(1));
        }
        return formulario;
    }

    public ContactoDTO aDTO() {
        return new ContactoDTO(
                nombres,
                apellidos,
                dni,
                new LinkedHashSet<>(telefonosIngresados()),
                new LinkedHashSet<>(correosIngresados())
        );
    }

    public List<String> telefonosIngresados() {
        return ingresados(telefono1, telefono2);
    }

    public List<String> correosIngresados() {
        return ingresados(correo1, correo2);
    }

    private List<String> ingresados(String primero, String segundo) {
        List<String> valores = new ArrayList<>(2);
        if (primero != null && !primero.isBlank()) {
            valores.add(primero);
        }
        if (segundo != null && !segundo.isBlank()) {
            valores.add(segundo);
        }
        return valores;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono1() {
        return telefono1;
    }

    public void setTelefono1(String telefono1) {
        this.telefono1 = telefono1;
    }

    public String getTelefono2() {
        return telefono2;
    }

    public void setTelefono2(String telefono2) {
        this.telefono2 = telefono2;
    }

    public String getCorreo1() {
        return correo1;
    }

    public void setCorreo1(String correo1) {
        this.correo1 = correo1;
    }

    public String getCorreo2() {
        return correo2;
    }

    public void setCorreo2(String correo2) {
        this.correo2 = correo2;
    }

    public MultipartFile getFoto() {
        return foto;
    }

    public void setFoto(MultipartFile foto) {
        this.foto = foto;
    }
}

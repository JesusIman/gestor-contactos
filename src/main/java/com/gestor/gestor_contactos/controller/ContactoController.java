package com.gestor.gestor_contactos.controller;

import com.gestor.gestor_contactos.dto.ContactoFormulario;
import com.gestor.gestor_contactos.exception.ContactoException;
import com.gestor.gestor_contactos.model.Contacto;
import com.gestor.gestor_contactos.service.ContactoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ContactoController {

    private final ContactoService contactoService;

    public ContactoController(ContactoService contactoService) {
        this.contactoService = contactoService;
    }

    @GetMapping("/contactos")
    public String listar(@RequestParam(required = false) String q, Model model) {
        List<Contacto> contactos;
        try {
            contactos = contactoService.buscarContactos(q);
        } catch (ContactoException exception) {
            contactos = List.of();
            model.addAttribute("error", exception.getMessage());
        }
        model.addAttribute("contactos", contactos);
        model.addAttribute("q", q == null ? "" : q);
        return "contactos/lista";
    }

    @GetMapping("/contactos/nuevo")
    public String nuevo(Model model) {
        prepararFormulario(model, new ContactoFormulario(), false, null);
        return "contactos/formulario";
    }

    @PostMapping("/contactos")
    public String crear(
            @ModelAttribute("formulario") ContactoFormulario formulario,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            contactoService.crearContacto(
                    formulario.aDTO(),
                    formulario.telefonosIngresados(),
                    formulario.correosIngresados(),
                    formulario.getFoto()
            );
            redirectAttributes.addFlashAttribute("mensaje", "Contacto creado.");
            return "redirect:/contactos";
        } catch (ContactoException exception) {
            prepararFormulario(model, formulario, false, null);
            model.addAttribute("error", exception.getMessage());
            return "contactos/formulario";
        }
    }

    @GetMapping("/contactos/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Contacto contacto = contactoService.obtenerPorId(id);
        prepararFormulario(model, ContactoFormulario.desde(contacto), true, id);
        return "contactos/formulario";
    }

    @PostMapping("/contactos/{id}/editar")
    public String actualizar(
            @PathVariable Long id,
            @ModelAttribute("formulario") ContactoFormulario formulario,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            contactoService.actualizarContacto(
                    id,
                    formulario.aDTO(),
                    formulario.telefonosIngresados(),
                    formulario.correosIngresados(),
                    formulario.getFoto()
            );
            redirectAttributes.addFlashAttribute("mensaje", "Contacto actualizado.");
            return "redirect:/contactos";
        } catch (ContactoException exception) {
            prepararFormulario(model, formulario, true, id);
            model.addAttribute("error", exception.getMessage());
            return "contactos/formulario";
        }
    }

    @GetMapping("/contactos/{id}/eliminar")
    public String confirmarEliminacion(@PathVariable Long id, Model model) {
        model.addAttribute("contacto", contactoService.obtenerPorId(id));
        model.addAttribute("id", id);
        return "contactos/confirmar-eliminacion";
    }

    @PostMapping("/contactos/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        try {
            contactoService.eliminarContacto(id);
            redirectAttributes.addFlashAttribute("mensaje", "Contacto eliminado.");
            return "redirect:/contactos";
        } catch (ContactoException exception) {
            model.addAttribute("contacto", contactoService.obtenerPorId(id));
            model.addAttribute("id", id);
            model.addAttribute("error", exception.getMessage());
            return "contactos/confirmar-eliminacion";
        }
    }

    private void prepararFormulario(
            Model model,
            ContactoFormulario formulario,
            boolean editando,
            Long id
    ) {
        model.addAttribute("formulario", formulario);
        model.addAttribute("editando", editando);
        model.addAttribute("id", id);
        model.addAttribute(
                "formAction",
                editando ? "/contactos/" + id + "/editar" : "/contactos"
        );
    }
}

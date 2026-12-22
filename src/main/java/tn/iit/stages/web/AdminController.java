package tn.iit.stages.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import tn.iit.stages.service.GestionService;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
  private final GestionService service;

  @lombok.Data @lombok.NoArgsConstructor @lombok.AllArgsConstructor
  public static class ContactForm {
    private Long id;
    @NotBlank private String nom;
    @NotBlank @Email private String email;
  }

  @GetMapping
  String tableau(Model m) {
    m.addAttribute("stages", service.stages());
    m.addAttribute("moyenne", service.avancementMoyen());
    m.addAttribute("termines", service.stagesTermines());
    for (String t : new String[]{"etudiants", "enseignants", "entreprises"}) {
      m.addAttribute(t, service.contacts(t));
    }
    return "admin";
  }

  @PostMapping("/stages")
  String affecter(@RequestParam Long etudiant, @RequestParam Long enseignant,
                  @RequestParam Long entreprise, @RequestParam String sujet) {
    service.affecter(etudiant, enseignant, entreprise, sujet);
    return "redirect:/admin";
  }

  @GetMapping("/{type}")
  String liste(@PathVariable("type") String type, @RequestParam(required = false) Long id, Model m) {
    var c = id == null ? null : service.contact(type, id);
    m.addAttribute("form", c == null
        ? new ContactForm(null, "", "")
        : new ContactForm(id, c.getNom(), c.getEmail()));
    m.addAttribute("liste", service.contacts(type));
    return "contacts";
  }

  @PostMapping("/{type}")
  String enregistrer(@PathVariable String type, @Valid @ModelAttribute("form") ContactForm form,
                     BindingResult errors, Model m) {
    if (errors.hasErrors()) {
      m.addAttribute("liste", service.contacts(type));
      return "contacts";
    }
    service.enregistrer(type, form.getId(), form.getNom(), form.getEmail());
    return "redirect:/admin/{type}";
  }

  @PostMapping("/{type}/{id}/supprimer")
  String supprimer(@PathVariable String type, @PathVariable Long id, RedirectAttributes r) {
    try {
      service.supprimer(type, id);
    } catch (org.springframework.dao.DataIntegrityViolationException e) {
      r.addFlashAttribute("erreur", "Suppression impossible : élément lié à un stage.");
    }
    return "redirect:/admin/{type}";
  }
}
package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.EleveService;
import app.gestionscolairee.services.FiliereService;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/eleves")
public class EleveController {

    private final EleveService eleveService;
    private final FiliereService filiereService;
    private final CoursService coursService;

    public EleveController(EleveService eleveService,
                           FiliereService filiereService,
                           CoursService coursService) {
        this.eleveService = eleveService;
        this.filiereService = filiereService;
        this.coursService = coursService;
    }


    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Eleve> elevesPage = eleveService.findAll(pageable);
        
        model.addAttribute("eleves", elevesPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", elevesPage.getTotalPages());
        model.addAttribute("totalItems", elevesPage.getTotalElements());
        model.addAttribute("pageSize", size);
        return "eleves/list";
    }


    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("eleve", new Eleve());
        model.addAttribute("filieres", filiereService.findAll());
        model.addAttribute("cours", coursService.findAll());
        return "eleves/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("eleve", eleveService.findById(id));
        model.addAttribute("filieres", filiereService.findAll());
        model.addAttribute("cours", coursService.findAll());
        return "eleves/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Eleve eleve,
                      @RequestParam(required = false) List<Long> coursIds,
                      RedirectAttributes redirectAttributes) {
        try {
            // Si c'est une modification, charger l'élève existant pour préserver le dossier
            if (eleve.getId() != null && eleve.getId() > 0) {
                Eleve existingEleve = eleveService.findById(eleve.getId());
                existingEleve.setNom(eleve.getNom());
                existingEleve.setPrenom(eleve.getPrenom());
                existingEleve.setFiliere(eleve.getFiliere());
                
                // Gérer les cours
                if (coursIds != null && !coursIds.isEmpty()) {
                    List<app.gestionscolairee.entities.Cours> coursList = new java.util.ArrayList<>();
                    for (Long coursId : coursIds) {
                        coursList.add(coursService.findById(coursId));
                    }
                    existingEleve.setCours(coursList);
                } else {
                    existingEleve.setCours(new java.util.ArrayList<>());
                }
                
                eleve = existingEleve;
            } else {
                // Pour la création, gérer les cours depuis coursIds
                if (coursIds != null && !coursIds.isEmpty()) {
                    List<app.gestionscolairee.entities.Cours> coursList = new java.util.ArrayList<>();
                    for (Long coursId : coursIds) {
                        coursList.add(coursService.findById(coursId));
                    }
                    eleve.setCours(coursList);
                }
            }
            
            eleveService.save(eleve);
            redirectAttributes.addFlashAttribute("success", 
                eleve.getId() == null ? "Élève ajouté avec succès ! Le dossier administratif a été créé automatiquement." 
                                      : "Élève modifié avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la sauvegarde: " + e.getMessage());
        }
        return "redirect:/eleves";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("eleve", eleveService.findById(id));
        return "eleves/details";
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        eleveService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Élève supprimé avec succès !");
        return "redirect:/eleves";
    }
}


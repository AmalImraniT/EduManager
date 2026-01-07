package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.EleveService;
import app.gestionscolairee.services.FiliereService;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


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
    public String list(Model model) {
        // Récupère tous les élèves et les ajoute au modèle
        model.addAttribute("eleves", eleveService.findAll());

        return "eleves/list";
    }


    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("eleve", new Eleve());
        model.addAttribute("filieres", filiereService.findAll());
        // Ajoute la liste des cours pour le select multiple
        model.addAttribute("cours", coursService.findAll());
        return "eleves/form";
    }


    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        // Récupère l'élève par son ID
        model.addAttribute("eleve", eleveService.findById(id));
        model.addAttribute("filieres", filiereService.findAll());
        model.addAttribute("cours", coursService.findAll());
        return "eleves/form";
    }

    @PostMapping("/save")
    public String save(Eleve eleve, @RequestParam(required = false) List<Long> coursIds) {
        // Si des cours ont été sélectionnés, on les associe à l'élève
        if (coursIds != null && !coursIds.isEmpty()) {
            List<Cours> coursList = new ArrayList<>();
            for (Long coursId : coursIds) {
                coursList.add(coursService.findById(coursId));
            }
            eleve.setCours(coursList);
        }

        eleveService.save(eleve);

        return "redirect:/eleves";
    }


    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("eleve", eleveService.findById(id));
        return "eleves/details";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        eleveService.deleteById(id);
        return "redirect:/eleves";
    }
}

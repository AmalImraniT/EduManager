package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.entities.Eleve;
import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.EleveService;
import app.gestionscolairee.services.FiliereService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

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
        model.addAttribute("eleves", eleveService.findAll());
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
    public String save(Eleve eleve, @RequestParam(required = false) List<Long> coursIds) {
        if (coursIds != null && !coursIds.isEmpty()) {
            List<Cours> coursList = new ArrayList<>();
            for (Long coursId : coursIds) {
                Cours cours = coursService.findById(coursId);
                if (cours != null) {
                    coursList.add(cours);
                }
            }
            eleve.setCours(coursList);
        } else {
            eleve.setCours(new ArrayList<>());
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


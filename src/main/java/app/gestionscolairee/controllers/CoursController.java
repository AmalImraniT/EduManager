package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.FiliereService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/cours")
public class CoursController {


    private final CoursService coursService;
    private final FiliereService filiereService;

    public CoursController(CoursService coursService, FiliereService filiereService) {
        this.coursService = coursService;
        this.filiereService = filiereService;
    }


    @GetMapping
    public String list(Model model) {

        model.addAttribute("cours", coursService.findAll());
        model.addAttribute("filieres", filiereService.findAll());
        return "cours/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        // Objet vide pour le formulaire th:object
        model.addAttribute("cours", new Cours());
        // Liste des filières pour le select
        model.addAttribute("filieres", filiereService.findAll());
        return "cours/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {

        model.addAttribute("cours", coursService.findById(id));
        model.addAttribute("filieres", filiereService.findAll());
        return "cours/form";
    }

    @PostMapping("/save")
    public String save(Cours cours) {
        coursService.save(cours);
        // redirect: évite le problème de double soumission du formulaire
        return "redirect:/cours";
    }


    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        coursService.deleteById(id);
        return "redirect:/cours";
    }
}

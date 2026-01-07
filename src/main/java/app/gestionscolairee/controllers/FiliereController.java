package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.services.FiliereService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;


@Controller
@RequestMapping("/filieres")
public class FiliereController {

    private final FiliereService filiereService;


    public FiliereController(FiliereService filiereService) {
        this.filiereService = filiereService;
    }


    @GetMapping
    public String list(Model model) {
        model.addAttribute("filieres", filiereService.findAll());
        return "filieres/list";
    }


    @GetMapping("/add")
    public String addForm(Model model) {
        // Nouvel objet vide pour le formulaire
        model.addAttribute("filiere", new Filiere());
        return "filieres/form";
    }


    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("filiere", filiereService.findById(id));
        return "filieres/form";
    }

    @PostMapping("/save")
    public String save(Filiere filiere) {
        filiereService.save(filiere);
        return "redirect:/filieres";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("filiere", filiereService.findById(id));
        return "filieres/details";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        filiereService.deleteById(id);
        return "redirect:/filieres";
    }
}

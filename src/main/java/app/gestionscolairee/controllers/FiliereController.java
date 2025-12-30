package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Filiere;
import app.gestionscolairee.services.FiliereService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        if (!model.containsAttribute("filiere")) {
            model.addAttribute("filiere", new Filiere());
        }
        return "filieres/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        if (!model.containsAttribute("filiere")) {
            model.addAttribute("filiere", filiereService.findById(id));
        }
        return "filieres/form";
    }

    @PostMapping("/save")
    public String save(Filiere filiere, RedirectAttributes redirectAttributes) {
        filiereService.save(filiere);
        redirectAttributes.addFlashAttribute("success", 
                filiere.getId() == null ? 
                        "Filière ajoutée avec succès !" : 
                        "Filière modifiée avec succès !");
        return "redirect:/filieres";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        model.addAttribute("filiere", filiereService.findById(id));
        return "filieres/details";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        filiereService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Filière supprimée avec succès !");
        return "redirect:/filieres";
    }
}

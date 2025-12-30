package app.gestionscolairee.controllers;

import app.gestionscolairee.entities.Cours;
import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.FiliereService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
    public String list(@RequestParam(required = false) Long filiereId,
                      @RequestParam(defaultValue = "0") int page,
                      @RequestParam(defaultValue = "10") int size,
                      Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Cours> coursPage;
        
        if (filiereId != null && filiereId != 0) {
            // Vérifier que la filière existe
            try {
                filiereService.findById(filiereId);
                coursPage = coursService.findByFiliereId(filiereId, pageable);
                if (coursPage != null) {
                    model.addAttribute("selectedFiliereId", filiereId);
                } else {
                    coursPage = coursService.findAll(pageable);
                }
            } catch (Exception e) {
                // Si la filière n'existe pas, afficher tous les cours
                coursPage = coursService.findAll(pageable);
                model.addAttribute("error", "La filière sélectionnée n'existe plus");
            }
        } else {
            coursPage = coursService.findAll(pageable);
        }
        
        model.addAttribute("cours", coursPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursPage.getTotalPages());
        model.addAttribute("totalItems", coursPage.getTotalElements());
        model.addAttribute("pageSize", size);
        model.addAttribute("filieres", filiereService.findAll());
        return "cours/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("cours", new Cours());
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
    public String save(Cours cours, RedirectAttributes redirectAttributes) {
        coursService.save(cours);
        redirectAttributes.addFlashAttribute("success", 
                cours.getId() == null ? 
                        "Cours ajouté avec succès !" : 
                        "Cours modifié avec succès !");
        return "redirect:/cours";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        coursService.deleteById(id);
        redirectAttributes.addFlashAttribute("success", "Cours supprimé avec succès !");
        return "redirect:/cours";
    }
}

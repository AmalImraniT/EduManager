package app.gestionscolairee.controllers;

import app.gestionscolairee.services.CoursService;
import app.gestionscolairee.services.EleveService;
import app.gestionscolairee.services.FiliereService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Contrôleur pour la page d'accueil.
 * 
 * @Controller : indique un contrôleur Spring MVC
 * Pas de @RequestMapping car on veut mapper directement "/"
 */
@Controller
public class HomeController {

    // Services pour récupérer les statistiques
    private final EleveService eleveService;
    private final FiliereService filiereService;
    private final CoursService coursService;

    public HomeController(EleveService eleveService, 
                          FiliereService filiereService, 
                          CoursService coursService) {
        this.eleveService = eleveService;
        this.filiereService = filiereService;
        this.coursService = coursService;
    }


    @GetMapping("/")
    public String index(Model model) {

        model.addAttribute("elevesCount", eleveService.findAll().size());
        model.addAttribute("filieresCount", filiereService.findAll().size());
        model.addAttribute("coursCount", coursService.findAll().size());
        return "index";
    }
}

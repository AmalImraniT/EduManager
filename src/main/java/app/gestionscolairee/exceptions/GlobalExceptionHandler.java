package app.gestionscolairee.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException e, 
                                        RedirectAttributes redirectAttributes,
                                        HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return getRedirectPath(request);
    }

    @ExceptionHandler(InvalidOperationException.class)
    public String handleInvalidOperation(InvalidOperationException e, 
                                       RedirectAttributes redirectAttributes,
                                       HttpServletRequest request) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        String referer = request.getHeader("Referer");
        
        // Si l'erreur vient d'un formulaire, rediriger vers le formulaire
        if (referer != null) {
            if (referer.contains("/eleves/add") || referer.contains("/eleves/edit")) {
                return "redirect:/eleves/add";
            } else if (referer.contains("/filieres/add") || referer.contains("/filieres/edit")) {
                return "redirect:/filieres/add";
            } else if (referer.contains("/cours/add") || referer.contains("/cours/edit")) {
                return "redirect:/cours/add";
            }
        }
        return getRedirectPath(request);
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception e, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", "Une erreur inattendue s'est produite: " + e.getMessage());
        return "redirect:/";
    }
    
    private String getRedirectPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path.contains("/eleves")) return "redirect:/eleves";
        if (path.contains("/filieres")) return "redirect:/filieres";
        if (path.contains("/cours")) return "redirect:/cours";
        return "redirect:/";
    }
}


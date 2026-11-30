package hu.unideb.inf.hibajegykezelo.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalisKivetelKezelo {

    @ExceptionHandler(AccessDeniedException.class)
    public String jogosultsagiHiba(AccessDeniedException ex, Model model) {
        model.addAttribute("hibaCim", "Hozzáférés megtagadva");
        model.addAttribute("hibaUzenet", ex.getMessage());
        return "hiba";
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public String uzletiHiba(RuntimeException ex, Model model) {
        model.addAttribute("hibaCim", "Sikertelen művelet");
        model.addAttribute("hibaUzenet", ex.getMessage());
        return "hiba";
    }
}

package hu.unideb.inf.hibajegykezelo.controller;

import hu.unideb.inf.hibajegykezelo.service.FelhasznaloService;
import hu.unideb.inf.hibajegykezelo.service.TorzsadatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final FelhasznaloService felhasznaloService;
    private final TorzsadatService torzsadatService;

    @GetMapping("/bejelentkezes")
    public String bejelentkezesOldal() {
        return "auth/bejelentkezes";
    }

    @GetMapping("/regisztracio")
    public String regisztracioOldal(Model model) {
        model.addAttribute("reszlegek", torzsadatService.osszesReszleg());
        return "auth/regisztracio";
    }

    @PostMapping("/regisztracio")
    public String regisztracioFeldolgozas(
            @RequestParam String meghivoKod,
            @RequestParam String nev,
            @RequestParam String felhasznalonev,
            @RequestParam String email,
            @RequestParam String jelszo,
            @RequestParam(required = false) Long reszlegId,
            RedirectAttributes redirectAttributes,
            Model model) {
        try {
            felhasznaloService.regisztral(meghivoKod, nev, felhasznalonev, email, jelszo, reszlegId);
            redirectAttributes.addFlashAttribute("siker", "Sikeres regisztráció! Most már bejelentkezhetsz.");
            return "redirect:/bejelentkezes";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("hiba", ex.getMessage());
            model.addAttribute("reszlegek", torzsadatService.osszesReszleg());
            return "auth/regisztracio";
        }
    }
}

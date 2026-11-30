package hu.unideb.inf.hibajegykezelo.controller;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import hu.unideb.inf.hibajegykezelo.entity.Kategoria;
import hu.unideb.inf.hibajegykezelo.entity.MeghivoKod;
import hu.unideb.inf.hibajegykezelo.entity.Reszleg;
import hu.unideb.inf.hibajegykezelo.repository.AllapotNaploRepository;
import hu.unideb.inf.hibajegykezelo.repository.HibajegyRepository;
import hu.unideb.inf.hibajegykezelo.repository.HozzaszolasRepository;
import hu.unideb.inf.hibajegykezelo.service.AdatAlaphelyzetService;
import hu.unideb.inf.hibajegykezelo.service.FelhasznaloService;
import hu.unideb.inf.hibajegykezelo.service.TorzsadatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final FelhasznaloService felhasznaloService;
    private final TorzsadatService torzsadatService;
    private final AdatAlaphelyzetService adatAlaphelyzetService;
    private final HibajegyRepository hibajegyRepository;
    private final HozzaszolasRepository hozzaszolasRepository;
    private final AllapotNaploRepository allapotNaploRepository;

    @GetMapping("/felhasznalok")
    public String felhasznalok(Principal principal, Model model) {
        model.addAttribute("aktualisFelhasznalo", felhasznaloService.keresFelhasznalonevAlapjan(principal.getName()));
        model.addAttribute("felhasznalok", felhasznaloService.osszesFelhasznalo());
        model.addAttribute("meghivoKodok", felhasznaloService.osszesMeghivoKod());
        model.addAttribute("szerepkorok", felhasznaloService.osszesSzerepkor());
        model.addAttribute("reszlegek", torzsadatService.osszesReszleg());
        return "admin/felhasznalok";
    }

    @PostMapping("/meghivokodok")
    public String meghivoKodGeneralas(
            @RequestParam Long szerepkorId,
            @RequestParam(required = false) String megjegyzes,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo admin = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        MeghivoKod uj = felhasznaloService.meghivoKodGeneralas(szerepkorId, megjegyzes, admin);
        redirectAttributes.addFlashAttribute("siker", "Új meghívókód létrehozva: " + uj.getKod());
        return "redirect:/admin/felhasznalok";
    }

    @PostMapping("/meghivokodok/{id}/torles")
    public String meghivoKodTorles(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            felhasznaloService.meghivoKodTorles(id);
            redirectAttributes.addFlashAttribute("siker", "Meghívókód törölve.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("hiba", ex.getMessage());
        }
        return "redirect:/admin/felhasznalok";
    }

    @PostMapping("/felhasznalok/{id}")
    public String felhasznaloModositasa(
            @PathVariable Long id,
            @RequestParam Long szerepkorId,
            @RequestParam(required = false) Long reszlegId,
            @RequestParam(defaultValue = "false") boolean aktiv,
            RedirectAttributes redirectAttributes) {
        felhasznaloService.adminModositas(id, szerepkorId, reszlegId, aktiv);
        redirectAttributes.addFlashAttribute("siker", "Felhasználó jogosultságai frissítve.");
        return "redirect:/admin/felhasznalok";
    }

    @GetMapping("/kategoriak")
    public String kategoriak(Principal principal, Model model) {
        model.addAttribute("aktualisFelhasznalo", felhasznaloService.keresFelhasznalonevAlapjan(principal.getName()));
        model.addAttribute("kategoriak", torzsadatService.osszesKategoria());
        return "admin/kategoriak";
    }

    @PostMapping("/kategoriak")
    public String kategoriaLetrehozas(
            @RequestParam String nev,
            @RequestParam(required = false) String leiras,
            @RequestParam(defaultValue = "24") int slaOra,
            RedirectAttributes redirectAttributes) {
        try {
            Kategoria k = new Kategoria();
            k.setNev(nev.trim());
            k.setLeiras(leiras != null ? leiras.trim() : null);
            k.setSlaOra(slaOra);
            torzsadatService.kategoriaMentes(k);
            redirectAttributes.addFlashAttribute("siker", "Kategória létrehozva.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("hiba", ex.getMessage());
        }
        return "redirect:/admin/kategoriak";
    }

    @PostMapping("/kategoriak/{id}/torles")
    public String kategoriaTorles(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            torzsadatService.kategoriaTorles(id);
            redirectAttributes.addFlashAttribute("siker", "Kategória törölve.");
        } catch (IllegalStateException ex) {
            redirectAttributes.addFlashAttribute("hiba", ex.getMessage());
        }
        return "redirect:/admin/kategoriak";
    }

    @GetMapping("/reszlegek")
    public String reszlegek(Principal principal, Model model) {
        model.addAttribute("aktualisFelhasznalo", felhasznaloService.keresFelhasznalonevAlapjan(principal.getName()));
        model.addAttribute("reszlegek", torzsadatService.osszesReszleg());
        return "admin/reszlegek";
    }

    @PostMapping("/reszlegek")
    public String reszlegLetrehozas(
            @RequestParam String nev,
            @RequestParam String kod,
            @RequestParam(required = false) String leiras,
            RedirectAttributes redirectAttributes) {
        try {
            Reszleg r = new Reszleg();
            r.setNev(nev.trim());
            r.setKod(kod.trim());
            r.setLeiras(leiras != null ? leiras.trim() : null);
            torzsadatService.reszlegMentes(r);
            redirectAttributes.addFlashAttribute("siker", "Részleg létrehozva.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("hiba", ex.getMessage());
        }
        return "redirect:/admin/reszlegek";
    }

    @PostMapping("/reszlegek/{id}/torles")
    public String reszlegTorles(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            torzsadatService.reszlegTorles(id);
            redirectAttributes.addFlashAttribute("siker", "Részleg törölve.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("hiba", "A részleg nem törölhető, mert felhasználók tartoznak hozzá.");
        }
        return "redirect:/admin/reszlegek";
    }

    @PostMapping("/adatbazis-alaphelyzet")
    public String adatbazisAlaphelyzet(RedirectAttributes redirectAttributes) {
        adatAlaphelyzetService.alaphelyzetbeAllit();
        redirectAttributes.addFlashAttribute("siker", "Az adatbázis visszaállítva az alapértelmezett tesztállapotba.");
        return "redirect:/admin/felhasznalok";
    }

    @GetMapping("/attekinto")
    public String adatbazisAttekinto(Principal principal, Model model) {
        model.addAttribute("aktualisFelhasznalo", felhasznaloService.keresFelhasznalonevAlapjan(principal.getName()));
        model.addAttribute("szerepkorok", felhasznaloService.osszesSzerepkor());
        model.addAttribute("reszlegek", torzsadatService.osszesReszleg());
        model.addAttribute("felhasznalok", felhasznaloService.osszesFelhasznalo());
        model.addAttribute("kategoriak", torzsadatService.osszesKategoria());
        model.addAttribute("hibajegyek", hibajegyRepository.findAll());
        model.addAttribute("hozzaszolasok", hozzaszolasRepository.findAll());
        model.addAttribute("naplok", allapotNaploRepository.findAll());
        model.addAttribute("meghivoKodok", felhasznaloService.osszesMeghivoKod());
        return "admin/attekinto";
    }
}

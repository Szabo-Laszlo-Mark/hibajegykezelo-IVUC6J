package hu.unideb.inf.hibajegykezelo.controller;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import hu.unideb.inf.hibajegykezelo.entity.Hibajegy;
import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import hu.unideb.inf.hibajegykezelo.entity.enums.Prioritas;
import hu.unideb.inf.hibajegykezelo.service.FelhasznaloService;
import hu.unideb.inf.hibajegykezelo.service.HibajegyService;
import hu.unideb.inf.hibajegykezelo.service.TorzsadatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HibajegyController {

    private final HibajegyService hibajegyService;
    private final FelhasznaloService felhasznaloService;
    private final TorzsadatService torzsadatService;

    @GetMapping("/")
    public String fooldal(
            @RequestParam(required = false) HibajegyAllapot allapot,
            @RequestParam(required = false) String kereses,
            Principal principal,
            Model model) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        List<Hibajegy> hibajegyek = hibajegyService.listazas(aktualis, allapot, kereses);

        model.addAttribute("aktualisFelhasznalo", aktualis);
        model.addAttribute("hibajegyek", hibajegyek);
        model.addAttribute("allapotok", HibajegyAllapot.values());
        model.addAttribute("kivalasztottAllapot", allapot);
        model.addAttribute("kereses", kereses);

        model.addAttribute("osszesDb", hibajegyService.osszesDarab());
        model.addAttribute("ujDb", hibajegyService.darabAllapotSzerint(HibajegyAllapot.UJ));
        model.addAttribute("folyamatbanDb", hibajegyService.darabAllapotSzerint(HibajegyAllapot.FOLYAMATBAN));
        model.addAttribute("megoldvaDb", hibajegyService.darabAllapotSzerint(HibajegyAllapot.MEGOLDVA));
        return "hibajegyek/lista";
    }

    @GetMapping("/hibajegyek/uj")
    public String ujHibajegyUrlap(Principal principal, Model model) {
        model.addAttribute("aktualisFelhasznalo", felhasznaloService.keresFelhasznalonevAlapjan(principal.getName()));
        model.addAttribute("kategoriak", torzsadatService.osszesKategoria());
        model.addAttribute("prioritasok", Prioritas.values());
        return "hibajegyek/urlap";
    }

    @PostMapping("/hibajegyek")
    public String ujHibajegyMentese(
            @RequestParam String cim,
            @RequestParam String leiras,
            @RequestParam Prioritas prioritas,
            @RequestParam Long kategoriaId,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        Hibajegy mentett = hibajegyService.letrehoz(cim, leiras, prioritas, kategoriaId, aktualis);
        redirectAttributes.addFlashAttribute("siker", "Hibajegy létrehozva: " + mentett.getAzonositoKod());
        return "redirect:/hibajegyek/" + mentett.getId();
    }

    @GetMapping("/hibajegyek/{id}")
    public String reszletek(@PathVariable Long id, Principal principal, Model model) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        Hibajegy hibajegy = hibajegyService.keresIdAlapjan(id, aktualis);

        model.addAttribute("aktualisFelhasznalo", aktualis);
        model.addAttribute("hibajegy", hibajegy);
        model.addAttribute("hozzaszolasok", hibajegyService.lathatoHozzaszolasok(id, aktualis));
        model.addAttribute("naplok", hibajegyService.naploBejegyzesek(id));
        model.addAttribute("allapotok", HibajegyAllapot.values());
        model.addAttribute("technikusok", felhasznaloService.aktivTechnikusok());
        return "hibajegyek/reszletek";
    }

    @GetMapping("/hibajegyek/{id}/szerkesztes")
    public String szerkesztesUrlap(@PathVariable Long id, Principal principal, Model model) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        Hibajegy hibajegy = hibajegyService.keresSzerkeszteshez(id, aktualis);

        model.addAttribute("aktualisFelhasznalo", aktualis);
        model.addAttribute("hibajegy", hibajegy);
        model.addAttribute("kategoriak", torzsadatService.osszesKategoria());
        model.addAttribute("prioritasok", Prioritas.values());
        return "hibajegyek/szerkesztes";
    }

    @PostMapping("/hibajegyek/{id}/szerkesztes")
    public String szerkesztesMentese(
            @PathVariable Long id,
            @RequestParam String cim,
            @RequestParam String leiras,
            @RequestParam Prioritas prioritas,
            @RequestParam Long kategoriaId,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.modosit(id, cim, leiras, prioritas, kategoriaId, aktualis);
        redirectAttributes.addFlashAttribute("siker", "A hibajegy adatai frissítve.");
        return "redirect:/hibajegyek/" + id;
    }

    @PostMapping("/hibajegyek/{id}/torles")
    public String torles(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.torol(id, aktualis);
        redirectAttributes.addFlashAttribute("siker", "A hibajegy törölve.");
        return "redirect:/";
    }

    @PostMapping("/hibajegyek/{id}/atvesz")
    public String atvesz(@PathVariable Long id, Principal principal, RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.atvesz(id, aktualis);
        redirectAttributes.addFlashAttribute("siker", "Hibajegy átvéve.");
        return "redirect:/hibajegyek/" + id;
    }

    @PostMapping("/hibajegyek/{id}/kioszt")
    public String kioszt(
            @PathVariable Long id,
            @RequestParam Long technikusId,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.kioszt(id, technikusId, aktualis);
        redirectAttributes.addFlashAttribute("siker", "Hibajegy kiosztva.");
        return "redirect:/hibajegyek/" + id;
    }

    @PostMapping("/hibajegyek/{id}/allapot")
    public String allapotValtas(
            @PathVariable Long id,
            @RequestParam HibajegyAllapot ujAllapot,
            @RequestParam(required = false) String megjegyzes,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.allapotValtas(id, ujAllapot, megjegyzes, aktualis);
        redirectAttributes.addFlashAttribute("siker", "Állapot módosítva: " + ujAllapot.getMegjelenitettNev());
        return "redirect:/hibajegyek/" + id;
    }

    @PostMapping("/hibajegyek/{id}/hozzaszolas")
    public String hozzaszolas(
            @PathVariable Long id,
            @RequestParam String szoveg,
            @RequestParam(defaultValue = "false") boolean belsoMegjegyzes,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        Felhasznalo aktualis = felhasznaloService.keresFelhasznalonevAlapjan(principal.getName());
        hibajegyService.hozzaszolasHozzaadas(id, szoveg, belsoMegjegyzes, aktualis);
        redirectAttributes.addFlashAttribute("siker", "Hozzászólás rögzítve.");
        return "redirect:/hibajegyek/" + id;
    }
}

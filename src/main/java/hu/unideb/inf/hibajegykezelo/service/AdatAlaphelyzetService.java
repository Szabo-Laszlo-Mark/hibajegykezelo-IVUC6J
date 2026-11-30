package hu.unideb.inf.hibajegykezelo.service;

import hu.unideb.inf.hibajegykezelo.entity.*;
import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import hu.unideb.inf.hibajegykezelo.entity.enums.Prioritas;
import hu.unideb.inf.hibajegykezelo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AdatAlaphelyzetService {

    private final SzerepkorRepository szerepkorRepository;
    private final ReszlegRepository reszlegRepository;
    private final FelhasznaloRepository felhasznaloRepository;
    private final KategoriaRepository kategoriaRepository;
    private final HibajegyRepository hibajegyRepository;
    private final HozzaszolasRepository hozzaszolasRepository;
    private final AllapotNaploRepository allapotNaploRepository;
    private final MeghivoKodRepository meghivoKodRepository;
    private final FelhasznaloService felhasznaloService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void alaphelyzetbeAllit() {
        allapotNaploRepository.deleteAllInBatch();
        hozzaszolasRepository.deleteAllInBatch();
        hibajegyRepository.deleteAllInBatch();
        meghivoKodRepository.deleteAllInBatch();
        felhasznaloRepository.deleteAllInBatch();
        kategoriaRepository.deleteAllInBatch();
        reszlegRepository.deleteAllInBatch();
        szerepkorRepository.deleteAllInBatch();

        mintaAdatokBetoltese();
    }

    @Transactional
    public void inicializalasHaUres() {
        if (szerepkorRepository.count() == 0) {
            mintaAdatokBetoltese();
        }
    }

    private void mintaAdatokBetoltese() {
        Szerepkor adminSzerep = szerepkorRepository.save(new Szerepkor(null, "ADMIN", "Rendszergazda és IT vezető"));
        Szerepkor techSzerep = szerepkorRepository.save(new Szerepkor(null, "TECHNIKUS", "IT támogatási technikus"));
        Szerepkor dolgozoSzerep = szerepkorRepository.save(new Szerepkor(null, "DOLGOZO", "Vállalati munkavállaló"));

        Reszleg itReszleg = reszlegRepository.save(new Reszleg(null, "IT Üzemeltetés", "IT", "Belső informatikai támogatás és infrastruktúra"));
        Reszleg fejlesztes = reszlegRepository.save(new Reszleg(null, "Szoftverfejlesztés", "DEV", "Termékfejlesztési csapat"));
        Reszleg penzugy = reszlegRepository.save(new Reszleg(null, "Pénzügy", "FIN", "Számvitel és kontrolling"));
        Reszleg hr = reszlegRepository.save(new Reszleg(null, "Humánerőforrás", "HR", "Munkavállalói ügyek és toborzás"));

        Felhasznalo admin = felhasznaloRepository.save(new Felhasznalo(
                null, "Kovács Gábor", "admin", "gabor.kovacs@vallalat.hu",
                passwordEncoder.encode("admin123"), true, adminSzerep, itReszleg));

        Felhasznalo tech1 = felhasznaloRepository.save(new Felhasznalo(
                null, "Nagy Eszter", "technikus", "eszter.nagy@vallalat.hu",
                passwordEncoder.encode("tech123"), true, techSzerep, itReszleg));

        Felhasznalo dolgozo1 = felhasznaloRepository.save(new Felhasznalo(
                null, "Szabó Márton", "dolgozo", "marton.szabo@vallalat.hu",
                passwordEncoder.encode("dolgozo123"), true, dolgozoSzerep, fejlesztes));

        Felhasznalo dolgozo2 = felhasznaloRepository.save(new Felhasznalo(
                null, "Tóth Anna", "anna", "anna.toth@vallalat.hu",
                passwordEncoder.encode("dolgozo123"), true, dolgozoSzerep, penzugy));

        felhasznaloRepository.save(new Felhasznalo(
                null, "Kiss Péter", "peter", "peter.kiss@vallalat.hu",
                passwordEncoder.encode("dolgozo123"), true, dolgozoSzerep, hr));

        Kategoria hardver = kategoriaRepository.save(new Kategoria(null, "Hardver", "Laptop, monitor, dokkoló és perifériák", 24));
        Kategoria szoftver = kategoriaRepository.save(new Kategoria(null, "Szoftver", "Telepítés, licenc, alkalmazáshibák", 16));
        Kategoria halozat = kategoriaRepository.save(new Kategoria(null, "Hálózat és VPN", "Wi-Fi, céges VPN, hálózati elérés", 8));
        Kategoria jogosultsag = kategoriaRepository.save(new Kategoria(null, "Jogosultság", "Belső rendszerekhez és mappákhoz való hozzáférés", 12));

        Hibajegy j1 = mentHibajegy("HJ-1001", "Nem csatlakozik a céges VPN otthonról",
                "Reggel óta tanúsítványhibával megszakad a VPN kapcsolat a céges laptopomon.",
                Prioritas.KRITIKUS, HibajegyAllapot.FOLYAMATBAN, dolgozo1, tech1, halozat, LocalDateTime.now().minusHours(5));

        Hibajegy j2 = mentHibajegy("HJ-1002", "Új könyvelőprogram telepítése szükséges",
                "A pénzügyi osztály új munkatársának gépére kell a számlázó kliens.",
                Prioritas.KOZEPES, HibajegyAllapot.UJ, dolgozo2, null, szoftver, LocalDateTime.now().minusHours(3));

        Hibajegy j3 = mentHibajegy("HJ-1003", "Második monitor villódzik dokkolón keresztül",
                "USB-C dokkolóról használva pár percenként elmegy a kép a külső monitoron.",
                Prioritas.MAGAS, HibajegyAllapot.VARAKOZIK, dolgozo1, tech1, hardver, LocalDateTime.now().minusDays(1));

        Hibajegy j4 = mentHibajegy("HJ-1004", "GitLab tároló hozzáférés igénylése",
                "A számlázási mikroszolgáltatás repójához kérnék olvasási és írási jogot.",
                Prioritas.ALACSONY, HibajegyAllapot.MEGOLDVA, dolgozo1, admin, jogosultsag, LocalDateTime.now().minusDays(2));

        hozzaszolasRepository.save(new Hozzaszolas(null, "Ellenőriztem a VPN profilt, lejárt a kliens tanúsítvány. Újragenerálom.", false, LocalDateTime.now().minusHours(4), j1, tech1));
        hozzaszolasRepository.save(new Hozzaszolas(null, "RADIUS szerver logban is látszik a lejárt cert, belső jegyzet.", true, LocalDateTime.now().minusHours(3), j1, tech1));
        hozzaszolasRepository.save(new Hozzaszolas(null, "Próbáltad már másik HDMI-kábellel? Úgy stabil maradt a kép?", false, LocalDateTime.now().minusHours(12), j3, tech1));

        allapotNaploRepository.save(new AllapotNaplo(null, null, HibajegyAllapot.UJ, "Hibajegy létrehozva.", LocalDateTime.now().minusHours(5), j1, dolgozo1));
        allapotNaploRepository.save(new AllapotNaplo(null, HibajegyAllapot.UJ, HibajegyAllapot.FOLYAMATBAN, "Technikus átvette a hibajegyet.", LocalDateTime.now().minusHours(4), j1, tech1));
        allapotNaploRepository.save(new AllapotNaplo(null, null, HibajegyAllapot.UJ, "Hibajegy létrehozva.", LocalDateTime.now().minusHours(3), j2, dolgozo2));
        allapotNaploRepository.save(new AllapotNaplo(null, HibajegyAllapot.FOLYAMATBAN, HibajegyAllapot.VARAKOZIK, "Visszajelzésre várunk a kábelcserével kapcsolatban.", LocalDateTime.now().minusHours(12), j3, tech1));
        allapotNaploRepository.save(new AllapotNaplo(null, HibajegyAllapot.FOLYAMATBAN, HibajegyAllapot.MEGOLDVA, "Jogosultság beállítva a csoportban.", LocalDateTime.now().minusDays(1), j4, admin));

        felhasznaloService.meghivoKodGeneralas(dolgozoSzerep.getId(), "Új munkavállalói belépés", admin);
        felhasznaloService.meghivoKodGeneralas(techSzerep.getId(), "Új IT technikus belépés", admin);
    }

    private Hibajegy mentHibajegy(String kod, String cim, String leiras, Prioritas prioritas,
                                  HibajegyAllapot allapot, Felhasznalo bejelento, Felhasznalo technikus,
                                  Kategoria kategoria, LocalDateTime letrehozva) {
        Hibajegy h = new Hibajegy();
        h.setAzonositoKod(kod);
        h.setCim(cim);
        h.setLeiras(leiras);
        h.setPrioritas(prioritas);
        h.setAllapot(allapot);
        h.setBejelento(bejelento);
        h.setTechnikus(technikus);
        h.setKategoria(kategoria);
        h.setLetrehozva(letrehozva);
        h.setFrissitve(letrehozva);
        return hibajegyRepository.save(h);
    }
}

package hu.unideb.inf.hibajegykezelo.service;

import hu.unideb.inf.hibajegykezelo.entity.*;
import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import hu.unideb.inf.hibajegykezelo.entity.enums.Prioritas;
import hu.unideb.inf.hibajegykezelo.repository.AllapotNaploRepository;
import hu.unideb.inf.hibajegykezelo.repository.HibajegyRepository;
import hu.unideb.inf.hibajegykezelo.repository.HozzaszolasRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HibajegyService {

    private final HibajegyRepository hibajegyRepository;
    private final HozzaszolasRepository hozzaszolasRepository;
    private final AllapotNaploRepository allapotNaploRepository;
    private final TorzsadatService torzsadatService;
    private final FelhasznaloService felhasznaloService;

    public List<Hibajegy> listazas(Felhasznalo aktualis, HibajegyAllapot allapotSzuro, String kereses) {
        List<Hibajegy> alap;
        if (tamogatoVagyAdmin(aktualis)) {
            alap = (allapotSzuro != null)
                    ? hibajegyRepository.findByAllapotOrderByFrissitveDesc(allapotSzuro)
                    : hibajegyRepository.findAllByOrderByFrissitveDesc();
        } else {
            alap = hibajegyRepository.findByBejelentoIdOrderByFrissitveDesc(aktualis.getId());
            if (allapotSzuro != null) {
                alap = alap.stream().filter(h -> h.getAllapot() == allapotSzuro).toList();
            }
        }

        if (kereses != null && !kereses.isBlank()) {
            String kifejezes = kereses.trim().toLowerCase();
            return alap.stream()
                    .filter(h -> h.getCim().toLowerCase().contains(kifejezes)
                            || h.getAzonositoKod().toLowerCase().contains(kifejezes)
                            || h.getLeiras().toLowerCase().contains(kifejezes))
                    .toList();
        }
        return alap;
    }

    public Hibajegy keresIdAlapjan(Long id, Felhasznalo aktualis) {
        Hibajegy hibajegy = hibajegyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A hibajegy nem található."));
        ellenorizOlvasasiJog(hibajegy, aktualis);
        return hibajegy;
    }

    public List<Hozzaszolas> lathatoHozzaszolasok(Long hibajegyId, Felhasznalo aktualis) {
        List<Hozzaszolas> osszes = hozzaszolasRepository.findByHibajegyIdOrderByLetrehozvaAsc(hibajegyId);
        if (tamogatoVagyAdmin(aktualis)) {
            return osszes;
        }
        return osszes.stream().filter(h -> !h.isBelsoMegjegyzes()).toList();
    }

    public List<AllapotNaplo> naploBejegyzesek(Long hibajegyId) {
        return allapotNaploRepository.findByHibajegyIdOrderByModositvaDesc(hibajegyId);
    }

    @Transactional
    public Hibajegy letrehoz(String cim, String leiras, Prioritas prioritas, Long kategoriaId, Felhasznalo bejelento) {
        Kategoria kategoria = torzsadatService.kategoriaKereses(kategoriaId);

        Hibajegy hibajegy = new Hibajegy();
        hibajegy.setCim(cim.trim());
        hibajegy.setLeiras(leiras.trim());
        hibajegy.setPrioritas(prioritas);
        hibajegy.setAllapot(HibajegyAllapot.UJ);
        hibajegy.setKategoria(kategoria);
        hibajegy.setBejelento(bejelento);
        hibajegy.setAzonositoKod("HJ-" + (1000 + hibajegyRepository.count() + 1));

        Hibajegy mentett = hibajegyRepository.save(hibajegy);

        AllapotNaplo naplo = new AllapotNaplo();
        naplo.setHibajegy(mentett);
        naplo.setRegiAllapot(null);
        naplo.setUjAllapot(HibajegyAllapot.UJ);
        naplo.setModosito(bejelento);
        naplo.setMegjegyzes("Hibajegy létrehozva.");
        allapotNaploRepository.save(naplo);

        return mentett;
    }

    public Hibajegy keresSzerkeszteshez(Long id, Felhasznalo aktualis) {
        Hibajegy hibajegy = keresIdAlapjan(id, aktualis);
        boolean admin = "ADMIN".equals(aktualis.getSzerepkor().getNev());
        boolean sajatUj = hibajegy.getBejelento().getId().equals(aktualis.getId())
                && hibajegy.getAllapot() == HibajegyAllapot.UJ;

        if (!admin && !sajatUj) {
            throw new AccessDeniedException("Csak új állapotú saját hibajegy módosítható, vagy adminisztrátori jogosultság szükséges.");
        }
        return hibajegy;
    }

    @Transactional
    public void modosit(Long id, String cim, String leiras, Prioritas prioritas, Long kategoriaId, Felhasznalo aktualis) {
        Hibajegy hibajegy = keresSzerkeszteshez(id, aktualis);

        hibajegy.setCim(cim.trim());
        hibajegy.setLeiras(leiras.trim());
        hibajegy.setPrioritas(prioritas);
        hibajegy.setKategoria(torzsadatService.kategoriaKereses(kategoriaId));
        hibajegyRepository.save(hibajegy);
    }

    @Transactional
    public void torol(Long id, Felhasznalo aktualis) {
        Hibajegy hibajegy = keresIdAlapjan(id, aktualis);
        boolean admin = "ADMIN".equals(aktualis.getSzerepkor().getNev());
        boolean sajatUj = hibajegy.getBejelento().getId().equals(aktualis.getId())
                && hibajegy.getAllapot() == HibajegyAllapot.UJ;

        if (!admin && !sajatUj) {
            throw new AccessDeniedException("Nincs jogosultság a hibajegy törléséhez.");
        }
        hibajegyRepository.delete(hibajegy);
    }

    @Transactional
    public void atvesz(Long id, Felhasznalo technikus) {
        if (!tamogatoVagyAdmin(technikus)) {
            throw new AccessDeniedException("Csak technikus vagy adminisztrátor vehet át hibajegyet.");
        }
        Hibajegy hibajegy = hibajegyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A hibajegy nem található."));

        hibajegy.setTechnikus(technikus);
        if (hibajegy.getAllapot() == HibajegyAllapot.UJ) {
            allapotRogzites(hibajegy, HibajegyAllapot.FOLYAMATBAN, technikus, "Technikus átvette a hibajegyet.");
        } else {
            hibajegyRepository.save(hibajegy);
        }
    }

    @Transactional
    public void kioszt(Long id, Long technikusId, Felhasznalo admin) {
        if (!"ADMIN".equals(admin.getSzerepkor().getNev())) {
            throw new AccessDeniedException("Csak adminisztrátor oszthat ki hibajegyet.");
        }
        Hibajegy hibajegy = hibajegyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A hibajegy nem található."));

        Felhasznalo technikus = felhasznaloService.osszesFelhasznalo().stream()
                .filter(f -> f.getId().equals(technikusId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("A kiválasztott technikus nem található."));

        hibajegy.setTechnikus(technikus);
        if (hibajegy.getAllapot() == HibajegyAllapot.UJ) {
            allapotRogzites(hibajegy, HibajegyAllapot.FOLYAMATBAN, admin,
                    "Kiosztva: " + technikus.getNev());
        } else {
            hibajegyRepository.save(hibajegy);
        }
    }

    @Transactional
    public void allapotValtas(Long id, HibajegyAllapot ujAllapot, String megjegyzes, Felhasznalo aktualis) {
        Hibajegy hibajegy = keresIdAlapjan(id, aktualis);
        HibajegyAllapot regi = hibajegy.getAllapot();
        if (regi == ujAllapot) {
            return;
        }

        if (tamogatoVagyAdmin(aktualis)) {
            allapotRogzites(hibajegy, ujAllapot, aktualis, megjegyzes);
            return;
        }

        boolean sajat = hibajegy.getBejelento().getId().equals(aktualis.getId());
        if (sajat && regi == HibajegyAllapot.MEGOLDVA && ujAllapot == HibajegyAllapot.LEZARVA) {
            allapotRogzites(hibajegy, ujAllapot, aktualis, megjegyzes);
            return;
        }
        if (sajat && (regi == HibajegyAllapot.MEGOLDVA || regi == HibajegyAllapot.VARAKOZIK)
                && ujAllapot == HibajegyAllapot.FOLYAMATBAN) {
            allapotRogzites(hibajegy, ujAllapot, aktualis, megjegyzes);
            return;
        }

        throw new AccessDeniedException("Nincs jogosultság ehhez az állapotváltáshoz.");
    }

    @Transactional
    public void hozzaszolasHozzaadas(Long hibajegyId, String szoveg, boolean belsoMegjegyzes, Felhasznalo szerzo) {
        Hibajegy hibajegy = keresIdAlapjan(hibajegyId, szerzo);
        if (belsoMegjegyzes && !tamogatoVagyAdmin(szerzo)) {
            belsoMegjegyzes = false;
        }

        Hozzaszolas hozzaszolas = new Hozzaszolas();
        hozzaszolas.setHibajegy(hibajegy);
        hozzaszolas.setSzerzo(szerzo);
        hozzaszolas.setSzoveg(szoveg.trim());
        hozzaszolas.setBelsoMegjegyzes(belsoMegjegyzes);
        hozzaszolasRepository.save(hozzaszolas);
    }

    public long darabAllapotSzerint(HibajegyAllapot allapot) {
        return hibajegyRepository.countByAllapot(allapot);
    }

    public long osszesDarab() {
        return hibajegyRepository.count();
    }

    private void allapotRogzites(Hibajegy hibajegy, HibajegyAllapot ujAllapot, Felhasznalo modosito, String megjegyzes) {
        HibajegyAllapot regi = hibajegy.getAllapot();
        hibajegy.setAllapot(ujAllapot);
        if (ujAllapot == HibajegyAllapot.LEZARVA) {
            hibajegy.setLezarva(LocalDateTime.now());
        } else {
            hibajegy.setLezarva(null);
        }
        hibajegyRepository.save(hibajegy);

        AllapotNaplo naplo = new AllapotNaplo();
        naplo.setHibajegy(hibajegy);
        naplo.setRegiAllapot(regi);
        naplo.setUjAllapot(ujAllapot);
        naplo.setModosito(modosito);
        naplo.setMegjegyzes((megjegyzes != null && !megjegyzes.isBlank()) ? megjegyzes.trim() : null);
        allapotNaploRepository.save(naplo);
    }

    private void ellenorizOlvasasiJog(Hibajegy hibajegy, Felhasznalo aktualis) {
        if (!tamogatoVagyAdmin(aktualis) && !hibajegy.getBejelento().getId().equals(aktualis.getId())) {
            throw new AccessDeniedException("Más felhasználó hibajegyéhez nincs hozzáférésed.");
        }
    }

    private boolean tamogatoVagyAdmin(Felhasznalo felhasznalo) {
        String szerep = felhasznalo.getSzerepkor().getNev();
        return "ADMIN".equals(szerep) || "TECHNIKUS".equals(szerep);
    }
}

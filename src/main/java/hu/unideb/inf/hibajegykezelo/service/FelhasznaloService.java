package hu.unideb.inf.hibajegykezelo.service;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import hu.unideb.inf.hibajegykezelo.entity.MeghivoKod;
import hu.unideb.inf.hibajegykezelo.entity.Reszleg;
import hu.unideb.inf.hibajegykezelo.entity.Szerepkor;
import hu.unideb.inf.hibajegykezelo.repository.FelhasznaloRepository;
import hu.unideb.inf.hibajegykezelo.repository.MeghivoKodRepository;
import hu.unideb.inf.hibajegykezelo.repository.ReszlegRepository;
import hu.unideb.inf.hibajegykezelo.repository.SzerepkorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FelhasznaloService {

    private static final String KOD_KARAKTEREK = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final FelhasznaloRepository felhasznaloRepository;
    private final SzerepkorRepository szerepkorRepository;
    private final ReszlegRepository reszlegRepository;
    private final MeghivoKodRepository meghivoKodRepository;
    private final PasswordEncoder passwordEncoder;

    public Felhasznalo keresFelhasznalonevAlapjan(String felhasznalonev) {
        return felhasznaloRepository.findByFelhasznalonev(felhasznalonev)
                .orElseThrow(() -> new IllegalArgumentException("A felhasználó nem található."));
    }

    public List<Felhasznalo> osszesFelhasznalo() {
        return felhasznaloRepository.findAll();
    }

    public List<Felhasznalo> aktivTechnikusok() {
        return felhasznaloRepository.findBySzerepkorNevInAndAktivTrue(List.of("TECHNIKUS", "ADMIN"));
    }

    public List<Szerepkor> osszesSzerepkor() {
        return szerepkorRepository.findAll();
    }

    public List<MeghivoKod> osszesMeghivoKod() {
        return meghivoKodRepository.findAllByOrderByLetrehozvaDesc();
    }

    @Transactional
    public MeghivoKod meghivoKodGeneralas(Long szerepkorId, String megjegyzes, Felhasznalo letrehozo) {
        Szerepkor szerepkor = szerepkorRepository.findById(szerepkorId)
                .orElseThrow(() -> new IllegalArgumentException("A szerepkör nem található."));

        String kod = veletlenKod(12);
        while (meghivoKodRepository.findByKod(kod).isPresent()) {
            kod = veletlenKod(12);
        }

        MeghivoKod uj = new MeghivoKod();
        uj.setKod(kod);
        uj.setSzerepkor(szerepkor);
        uj.setMegjegyzes((megjegyzes != null && !megjegyzes.isBlank()) ? megjegyzes.trim() : null);
        uj.setLetrehozo(letrehozo);
        uj.setFelhasznalva(false);
        return meghivoKodRepository.save(uj);
    }

    @Transactional
    public void meghivoKodTorles(Long id) {
        MeghivoKod kod = meghivoKodRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A meghívókód nem található."));
        if (kod.isFelhasznalva()) {
            throw new IllegalStateException("Felhasznált meghívókód nem törölhető.");
        }
        meghivoKodRepository.delete(kod);
    }

    @Transactional
    public synchronized Felhasznalo regisztral(String meghivoKodStr, String nev, String felhasznalonev,
                                               String email, String jelszo, Long reszlegId) {
        MeghivoKod meghivo = meghivoKodRepository.findByKod(meghivoKodStr.trim())
                .orElseThrow(() -> new IllegalArgumentException("Érvénytelen meghívókód."));

        if (meghivo.isFelhasznalva()) {
            throw new IllegalArgumentException("Ez a meghívókód már fel lett használva.");
        }
        if (felhasznaloRepository.existsByFelhasznalonevIgnoreCase(felhasznalonev)) {
            throw new IllegalArgumentException("Ez a felhasználónév már foglalt.");
        }
        if (felhasznaloRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Ez az e-mail cím már regisztrálva van.");
        }

        Reszleg reszleg = null;
        if (reszlegId != null) {
            reszleg = reszlegRepository.findById(reszlegId).orElse(null);
        }

        Felhasznalo uj = new Felhasznalo();
        uj.setNev(nev.trim());
        uj.setFelhasznalonev(felhasznalonev.trim());
        uj.setEmail(email.trim());
        uj.setJelszo(passwordEncoder.encode(jelszo));
        uj.setAktiv(true);
        uj.setSzerepkor(meghivo.getSzerepkor());
        uj.setReszleg(reszleg);

        Felhasznalo mentett = felhasznaloRepository.save(uj);
        meghivo.setFelhasznalva(true);
        meghivo.setFelhasznalta(mentett);
        meghivoKodRepository.save(meghivo);

        return mentett;
    }

    @Transactional
    public void adminModositas(Long felhasznaloId, Long szerepkorId, Long reszlegId, boolean aktiv) {
        Felhasznalo felhasznalo = felhasznaloRepository.findById(felhasznaloId)
                .orElseThrow(() -> new IllegalArgumentException("A felhasználó nem található."));
        Szerepkor szerepkor = szerepkorRepository.findById(szerepkorId)
                .orElseThrow(() -> new IllegalArgumentException("A szerepkör nem található."));

        Reszleg reszleg = null;
        if (reszlegId != null) {
            reszleg = reszlegRepository.findById(reszlegId).orElse(null);
        }

        felhasznalo.setSzerepkor(szerepkor);
        felhasznalo.setReszleg(reszleg);
        felhasznalo.setAktiv(aktiv);
        felhasznaloRepository.save(felhasznalo);
    }

    private String veletlenKod(int hossz) {
        StringBuilder sb = new StringBuilder(hossz);
        for (int i = 0; i < hossz; i++) {
            sb.append(KOD_KARAKTEREK.charAt(RANDOM.nextInt(KOD_KARAKTEREK.length())));
        }
        return sb.toString();
    }
}

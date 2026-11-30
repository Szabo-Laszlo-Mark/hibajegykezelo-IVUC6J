package hu.unideb.inf.hibajegykezelo.service;

import hu.unideb.inf.hibajegykezelo.entity.Kategoria;
import hu.unideb.inf.hibajegykezelo.entity.Reszleg;
import hu.unideb.inf.hibajegykezelo.repository.HibajegyRepository;
import hu.unideb.inf.hibajegykezelo.repository.KategoriaRepository;
import hu.unideb.inf.hibajegykezelo.repository.ReszlegRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TorzsadatService {

    private final KategoriaRepository kategoriaRepository;
    private final ReszlegRepository reszlegRepository;
    private final HibajegyRepository hibajegyRepository;

    public List<Kategoria> osszesKategoria() {
        return kategoriaRepository.findAll();
    }

    public Kategoria kategoriaKereses(Long id) {
        return kategoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A kategória nem található."));
    }

    @Transactional
    public Kategoria kategoriaMentes(Kategoria kategoria) {
        if (kategoria.getId() == null && kategoriaRepository.existsByNevIgnoreCase(kategoria.getNev())) {
            throw new IllegalArgumentException("Már létezik ilyen nevű kategória.");
        }
        return kategoriaRepository.save(kategoria);
    }

    @Transactional
    public void kategoriaTorles(Long id) {
        if (hibajegyRepository.countByKategoriaId(id) > 0) {
            throw new IllegalStateException("A kategória nem törölhető, mert tartozik hozzá hibajegy.");
        }
        kategoriaRepository.deleteById(id);
    }

    public List<Reszleg> osszesReszleg() {
        return reszlegRepository.findAll();
    }

    public Reszleg reszlegKereses(Long id) {
        return reszlegRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("A részleg nem található."));
    }

    @Transactional
    public Reszleg reszlegMentes(Reszleg reszleg) {
        if (reszleg.getId() == null) {
            if (reszlegRepository.existsByNevIgnoreCase(reszleg.getNev())) {
                throw new IllegalArgumentException("Már létezik ilyen nevű részleg.");
            }
            if (reszlegRepository.existsByKodIgnoreCase(reszleg.getKod())) {
                throw new IllegalArgumentException("Már létezik ilyen kódú részleg.");
            }
        }
        reszleg.setKod(reszleg.getKod().toUpperCase().trim());
        return reszlegRepository.save(reszleg);
    }

    @Transactional
    public void reszlegTorles(Long id) {
        reszlegRepository.deleteById(id);
    }
}

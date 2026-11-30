package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Felhasznalo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FelhasznaloRepository extends JpaRepository<Felhasznalo, Long> {
    Optional<Felhasznalo> findByFelhasznalonev(String felhasznalonev);
    boolean existsByFelhasznalonevIgnoreCase(String felhasznalonev);
    boolean existsByEmailIgnoreCase(String email);
    List<Felhasznalo> findBySzerepkorNevInAndAktivTrue(List<String> szerepkorNevek);
}

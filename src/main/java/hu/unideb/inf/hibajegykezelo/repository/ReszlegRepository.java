package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Reszleg;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReszlegRepository extends JpaRepository<Reszleg, Long> {
    Optional<Reszleg> findByKod(String kod);
    boolean existsByNevIgnoreCase(String nev);
    boolean existsByKodIgnoreCase(String kod);
}

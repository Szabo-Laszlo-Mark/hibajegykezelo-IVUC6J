package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Kategoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KategoriaRepository extends JpaRepository<Kategoria, Long> {
    Optional<Kategoria> findByNevIgnoreCase(String nev);
    boolean existsByNevIgnoreCase(String nev);
}

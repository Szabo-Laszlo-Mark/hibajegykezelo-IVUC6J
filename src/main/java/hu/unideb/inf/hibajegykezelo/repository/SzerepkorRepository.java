package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Szerepkor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SzerepkorRepository extends JpaRepository<Szerepkor, Long> {
    Optional<Szerepkor> findByNev(String nev);
}

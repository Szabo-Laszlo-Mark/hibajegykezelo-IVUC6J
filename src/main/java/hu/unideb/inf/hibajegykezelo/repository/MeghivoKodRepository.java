package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.MeghivoKod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MeghivoKodRepository extends JpaRepository<MeghivoKod, Long> {
    Optional<MeghivoKod> findByKod(String kod);
    List<MeghivoKod> findAllByOrderByLetrehozvaDesc();
}

package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Hibajegy;
import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HibajegyRepository extends JpaRepository<Hibajegy, Long> {
    List<Hibajegy> findAllByOrderByFrissitveDesc();
    List<Hibajegy> findByBejelentoIdOrderByFrissitveDesc(Long bejelentoId);
    List<Hibajegy> findByTechnikusIdOrderByFrissitveDesc(Long technikusId);
    List<Hibajegy> findByAllapotOrderByFrissitveDesc(HibajegyAllapot allapot);
    long countByAllapot(HibajegyAllapot allapot);
    long countByBejelentoId(Long bejelentoId);
    long countByTechnikusId(Long technikusId);
    long countByKategoriaId(Long kategoriaId);
}

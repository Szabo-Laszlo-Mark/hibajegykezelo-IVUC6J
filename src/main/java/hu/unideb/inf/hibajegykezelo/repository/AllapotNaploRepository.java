package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.AllapotNaplo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AllapotNaploRepository extends JpaRepository<AllapotNaplo, Long> {
    List<AllapotNaplo> findByHibajegyIdOrderByModositvaDesc(Long hibajegyId);
}

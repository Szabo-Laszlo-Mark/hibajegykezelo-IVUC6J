package hu.unideb.inf.hibajegykezelo.repository;

import hu.unideb.inf.hibajegykezelo.entity.Hozzaszolas;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HozzaszolasRepository extends JpaRepository<Hozzaszolas, Long> {
    List<Hozzaszolas> findByHibajegyIdOrderByLetrehozvaAsc(Long hibajegyId);
}

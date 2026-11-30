package hu.unideb.inf.hibajegykezelo.entity;

import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "allapot_naplo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AllapotNaplo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private HibajegyAllapot regiAllapot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HibajegyAllapot ujAllapot;

    @Column(length = 250)
    private String megjegyzes;

    @Column(nullable = false)
    private LocalDateTime modositva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hibajegy_id", nullable = false)
    private Hibajegy hibajegy;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "modosito_id", nullable = false)
    private Felhasznalo modosito;

    @PrePersist
    public void prePersist() {
        if (modositva == null) {
            modositva = LocalDateTime.now();
        }
    }
}

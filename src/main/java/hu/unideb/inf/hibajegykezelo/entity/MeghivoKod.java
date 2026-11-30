package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "meghivo_kodok")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MeghivoKod {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String kod;

    @Column(length = 120)
    private String megjegyzes;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "szerepkor_id", nullable = false)
    private Szerepkor szerepkor;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "letrehozo_id", nullable = false)
    private Felhasznalo letrehozo;

    @Column(nullable = false)
    private boolean felhasznalva = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "felhasznalta_id")
    private Felhasznalo felhasznalta;

    @Column(nullable = false)
    private LocalDateTime letrehozva;

    @PrePersist
    public void prePersist() {
        if (letrehozva == null) {
            letrehozva = LocalDateTime.now();
        }
    }
}

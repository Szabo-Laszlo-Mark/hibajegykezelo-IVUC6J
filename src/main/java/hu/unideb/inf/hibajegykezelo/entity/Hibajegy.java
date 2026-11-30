package hu.unideb.inf.hibajegykezelo.entity;

import hu.unideb.inf.hibajegykezelo.entity.enums.HibajegyAllapot;
import hu.unideb.inf.hibajegykezelo.entity.enums.Prioritas;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "hibajegyek")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Hibajegy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String azonositoKod;

    @NotBlank(message = "A hibajegy címe kötelező.")
    @Size(max = 140, message = "A cím legfeljebb 140 karakter lehet.")
    @Column(nullable = false, length = 140)
    private String cim;

    @NotBlank(message = "A hiba leírása kötelező.")
    @Size(max = 2000, message = "A leírás legfeljebb 2000 karakter lehet.")
    @Column(nullable = false, length = 2000)
    private String leiras;

    @NotNull(message = "A prioritás megadása kötelező.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioritas prioritas = Prioritas.KOZEPES;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private HibajegyAllapot allapot = HibajegyAllapot.UJ;

    @Column(nullable = false)
    private LocalDateTime letrehozva;

    @Column(nullable = false)
    private LocalDateTime frissitve;

    private LocalDateTime lezarva;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "bejelento_id", nullable = false)
    private Felhasznalo bejelento;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "technikus_id")
    private Felhasznalo technikus;

    @NotNull(message = "A kategória kiválasztása kötelező.")
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "kategoria_id", nullable = false)
    private Kategoria kategoria;

    @OneToMany(mappedBy = "hibajegy", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("letrehozva ASC")
    private List<Hozzaszolas> hozzaszolasok = new ArrayList<>();

    @OneToMany(mappedBy = "hibajegy", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("modositva DESC")
    private List<AllapotNaplo> allapotNaplok = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        LocalDateTime most = LocalDateTime.now();
        if (letrehozva == null) {
            letrehozva = most;
        }
        frissitve = most;
    }

    @PreUpdate
    public void preUpdate() {
        frissitve = LocalDateTime.now();
    }
}

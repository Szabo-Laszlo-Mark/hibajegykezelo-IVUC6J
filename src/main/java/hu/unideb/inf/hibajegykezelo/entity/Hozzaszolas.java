package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "hozzaszolasok")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Hozzaszolas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A hozzászólás szövege nem lehet üres.")
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String szoveg;

    @Column(nullable = false)
    private boolean belsoMegjegyzes = false;

    @Column(nullable = false)
    private LocalDateTime letrehozva;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hibajegy_id", nullable = false)
    private Hibajegy hibajegy;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "szerzo_id", nullable = false)
    private Felhasznalo szerzo;

    @PrePersist
    public void prePersist() {
        if (letrehozva == null) {
            letrehozva = LocalDateTime.now();
        }
    }
}

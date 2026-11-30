package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "felhasznalok")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Felhasznalo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A név megadása kötelező.")
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String nev;

    @NotBlank(message = "A felhasználónév kötelező.")
    @Size(min = 3, max = 50, message = "A felhasználónév 3 és 50 karakter között legyen.")
    @Column(nullable = false, unique = true, length = 50)
    private String felhasznalonev;

    @NotBlank(message = "Az e-mail cím kötelező.")
    @Email(message = "Érvénytelen e-mail formátum.")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String jelszo;

    @Column(nullable = false)
    private boolean aktiv = true;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "szerepkor_id", nullable = false)
    private Szerepkor szerepkor;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reszleg_id")
    private Reszleg reszleg;
}

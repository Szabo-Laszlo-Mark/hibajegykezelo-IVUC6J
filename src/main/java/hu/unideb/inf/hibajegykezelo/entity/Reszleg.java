package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reszlegek")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reszleg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A részleg neve kötelező.")
    @Size(max = 80, message = "A név legfeljebb 80 karakter lehet.")
    @Column(nullable = false, unique = true, length = 80)
    private String nev;

    @NotBlank(message = "A részleg kódja kötelező.")
    @Size(max = 16, message = "A kód legfeljebb 16 karakter lehet.")
    @Column(nullable = false, unique = true, length = 16)
    private String kod;

    @Size(max = 200, message = "A leírás legfeljebb 200 karakter lehet.")
    @Column(length = 200)
    private String leiras;
}

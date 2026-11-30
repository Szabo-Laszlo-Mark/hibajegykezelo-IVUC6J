package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kategoriak")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Kategoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "A kategória neve kötelező.")
    @Size(max = 60)
    @Column(nullable = false, unique = true, length = 60)
    private String nev;

    @Size(max = 200)
    @Column(length = 200)
    private String leiras;

    @Min(value = 1, message = "Az SLA határidő legalább 1 óra legyen.")
    @Column(nullable = false)
    private int slaOra = 24;
}

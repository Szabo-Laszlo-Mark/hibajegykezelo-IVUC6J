package hu.unideb.inf.hibajegykezelo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "szerepkorok")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Szerepkor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String nev;

    @Column(nullable = false, length = 120)
    private String leiras;
}

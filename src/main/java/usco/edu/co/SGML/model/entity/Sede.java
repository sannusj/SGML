package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import usco.edu.co.SGML.model.entity.Bloque;

@Entity
@Table(name = "sedes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sede {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String nombre;

    @Column(length = 255)
    private String direccion;

    @OneToMany(mappedBy = "sede")
    @Builder.Default
    private List<Bloque> bloques = new ArrayList<>();
}

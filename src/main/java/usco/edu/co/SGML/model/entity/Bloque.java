package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import usco.edu.co.SGML.model.entity.Piso;

@Entity
@Table(name = "bloques")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bloque {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_id", nullable = false)
    private Sede sede;

    @Column(nullable = false, length = 100)
    private String nombre;

    @OneToMany(mappedBy = "bloque")
    @Builder.Default
    private List<Piso> pisos = new ArrayList<>();
}

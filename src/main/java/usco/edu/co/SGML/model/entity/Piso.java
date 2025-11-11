package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import usco.edu.co.SGML.model.entity.Espacio;

@Entity
@Table(name = "pisos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Piso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bloque_id", nullable = false)
    private Bloque bloque;

    @Column(nullable = false)
    private Integer numero; // Ej: 1, 2, 3

    @OneToMany(mappedBy = "piso")
    @Builder.Default
    private List<Espacio> espacios = new ArrayList<>();
}

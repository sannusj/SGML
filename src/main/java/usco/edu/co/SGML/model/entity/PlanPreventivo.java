package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "planes_preventivos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlanPreventivo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "activo_id", unique = true)
    private Activo activo;

    private Integer frecuenciaDias;

    private LocalDate proximaFecha;

    @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CheckListItem> items = new ArrayList<>();

    @Column(length = 400)
    private String ultimaCausaReprogramacion;

    private LocalDate ultimaReprogramacionFechaAnterior;
    private LocalDate ultimaReprogramacionFechaNueva;
}

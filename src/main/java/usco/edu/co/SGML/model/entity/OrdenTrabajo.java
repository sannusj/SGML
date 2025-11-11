package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import usco.edu.co.SGML.model.entity.InsumoConsumido;

@Entity
@Table(name = "ordenes_trabajo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrdenTrabajo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "ticket_id", unique = true)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private User responsable;

    private LocalDate fechaProgramada;

    private LocalDate fechaCierre;

    @Column(length = 30)
    private String estado;

    private LocalDateTime tiempoInicio;
    private LocalDateTime tiempoFin;

    @OneToMany(mappedBy = "ordenTrabajo", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<InsumoConsumido> insumos = new ArrayList<>();

    @OneToMany(mappedBy = "ordenTrabajo", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ChecklistCorrectivoItem> checklist = new ArrayList<>();
}

package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "checklist_correctivo_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChecklistCorrectivoItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orden_trabajo_id", nullable = false)
    private OrdenTrabajo ordenTrabajo;

    @Column(nullable = false, length = 255)
    private String descripcion;

    @Builder.Default
    private boolean obligatorio = false;

    @Builder.Default
    private boolean cumplido = false;

    @Column(length = 300)
    private String observacion;
}


package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "insumos_consumidos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InsumoConsumido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "orden_trabajo_id", nullable = false)
    private OrdenTrabajo ordenTrabajo;

    @Column(nullable = false, length = 120)
    private String insumo;

    @Column(nullable = false)
    private Integer cantidad;

    @Column(length = 250)
    private String observacion;
}


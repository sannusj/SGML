package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "operario_carga")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperarioCarga {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operario_id", unique = true, nullable = false)
    private User operario;

    @Column(nullable = false)
    private int ticketsActivos;

    private LocalDateTime ultimaActualizacion;

    @PrePersist
    @PreUpdate
    void touch() {
        ultimaActualizacion = LocalDateTime.now();
    }
}


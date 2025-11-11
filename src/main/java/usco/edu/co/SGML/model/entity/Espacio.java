package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import usco.edu.co.SGML.model.enums.EspacioTipo;

@Entity
@Table(name = "espacios")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Espacio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "piso_id", nullable = false)
    private Piso piso;

    @Column(nullable = false, length = 150)
    private String nombre; // Ej: Aula 101, Lab Redes, Oficina 203

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EspacioTipo tipo;
}


package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "activos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Activo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(nullable = false, unique = true, length = 100)
    private String codigoInventario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dependencia_id")
    private Dependencia dependencia;

    @OneToOne(mappedBy = "activo", cascade = CascadeType.ALL)
    private PlanPreventivo planPreventivo;

    @OneToMany(mappedBy = "activo")
    @Builder.Default
    private List<Ticket> tickets = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "activo_responsables",
            joinColumns = @JoinColumn(name = "activo_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Builder.Default
    private Set<User> responsables = new HashSet<>();
}

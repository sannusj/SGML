package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import usco.edu.co.SGML.model.enums.CategoriaTicket;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "perfiles_operario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerfilOperario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User operario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sede_principal_id")
    private Sede sedePrincipal;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "perfil_operario_habilidades", joinColumns = @JoinColumn(name = "perfil_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "habilidad", length = 40, nullable = false)
    @Builder.Default
    private Set<CategoriaTicket> habilidades = new HashSet<>();

    @Column(name = "distancia_maxima_km")
    private Integer distanciaMaximaKm;
}


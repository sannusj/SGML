package usco.edu.co.SGML.model.entity;

import jakarta.persistence.*;
import lombok.*;
import usco.edu.co.SGML.model.enums.TicketState;

import java.time.LocalDateTime;

@Entity
@Table(name = "ticket_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 30)
    private TicketState estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", length = 30)
    private TicketState estadoNuevo;

    @Column(length = 150)
    private String usuario;

    @Column(length = 500)
    private String motivo;

    private LocalDateTime fecha;

    @PrePersist
    void prePersist() { this.fecha = LocalDateTime.now(); }
}


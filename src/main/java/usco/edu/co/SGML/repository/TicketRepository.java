package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.model.enums.Prioridad;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByEstado(TicketState estado);
    List<Ticket> findByCreadorUsername(String username);
    Optional<Ticket> findByCodigo(String codigo);

    @Query("select count(t) from Ticket t where t.fechaCreacion between :inicio and :fin")
    long countByFechaCreacionBetween(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);

    long countByPrioridadAndFechaCreacionBetween(Prioridad prioridad, LocalDateTime inicio, LocalDateTime fin);
}

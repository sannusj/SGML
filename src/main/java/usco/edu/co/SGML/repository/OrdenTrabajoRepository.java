package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.OrdenTrabajo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdenTrabajoRepository extends JpaRepository<OrdenTrabajo, Long> {
    Optional<OrdenTrabajo> findByTicketId(Long ticketId);
    List<OrdenTrabajo> findByResponsableIdAndTiempoInicioBetween(Long responsableId, LocalDateTime inicio, LocalDateTime fin);
}

package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.TicketHistory;

import java.util.List;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    List<TicketHistory> findByTicketIdOrderByFechaAsc(Long ticketId);
}


package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.Evidencia;

import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {
    List<Evidencia> findByTicketId(Long ticketId);
}


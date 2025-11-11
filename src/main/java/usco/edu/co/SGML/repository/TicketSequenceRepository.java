package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;
import usco.edu.co.SGML.model.entity.TicketSequence;

import jakarta.persistence.LockModeType;

@Repository
public interface TicketSequenceRepository extends JpaRepository<TicketSequence, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    TicketSequence findByYear(Integer year);
}

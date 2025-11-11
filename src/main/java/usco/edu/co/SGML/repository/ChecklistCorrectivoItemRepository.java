package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.ChecklistCorrectivoItem;

import java.util.List;

public interface ChecklistCorrectivoItemRepository extends JpaRepository<ChecklistCorrectivoItem, Long> {
    List<ChecklistCorrectivoItem> findByOrdenTrabajoId(Long ordenTrabajoId);
}


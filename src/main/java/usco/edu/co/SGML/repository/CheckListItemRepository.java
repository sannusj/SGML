package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.CheckListItem;

public interface CheckListItemRepository extends JpaRepository<CheckListItem, Long> {
}


package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.CheckListItemDTO;
import usco.edu.co.SGML.model.entity.CheckListItem;

@Component
public class CheckListItemMapper {
    public CheckListItemDTO toDTO(CheckListItem c) {
        CheckListItemDTO dto = new CheckListItemDTO();
        dto.setId(c.getId());
        dto.setPlanId(c.getPlan() != null ? c.getPlan().getId() : null);
        dto.setDescripcion(c.getDescripcion());
        dto.setObligatorio(c.isObligatorio());
        return dto;
    }
}


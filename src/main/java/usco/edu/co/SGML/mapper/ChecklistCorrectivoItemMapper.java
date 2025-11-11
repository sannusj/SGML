package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.ChecklistCorrectivoItemDTO;
import usco.edu.co.SGML.model.entity.ChecklistCorrectivoItem;

@Component
public class ChecklistCorrectivoItemMapper {
    public ChecklistCorrectivoItemDTO toDTO(ChecklistCorrectivoItem i) {
        ChecklistCorrectivoItemDTO dto = new ChecklistCorrectivoItemDTO();
        dto.setId(i.getId());
        dto.setDescripcion(i.getDescripcion());
        dto.setObligatorio(i.isObligatorio());
        dto.setCumplido(i.isCumplido());
        dto.setObservacion(i.getObservacion());
        return dto;
    }
}


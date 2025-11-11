package usco.edu.co.SGML.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.PlanPreventivoDTO;
import usco.edu.co.SGML.model.entity.PlanPreventivo;

import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PlanPreventivoMapper {

    private final CheckListItemMapper checkListItemMapper;

    public PlanPreventivoDTO toDTO(PlanPreventivo p) {
        PlanPreventivoDTO dto = new PlanPreventivoDTO();
        dto.setId(p.getId());
        dto.setActivoId(p.getActivo() != null ? p.getActivo().getId() : null);
        dto.setFrecuenciaDias(p.getFrecuenciaDias());
        dto.setProximaFecha(p.getProximaFecha());
        dto.setItems(p.getItems().stream().map(checkListItemMapper::toDTO).collect(Collectors.toList()));
        return dto;
    }
}


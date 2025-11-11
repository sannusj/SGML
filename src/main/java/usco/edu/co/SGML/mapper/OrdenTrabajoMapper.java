package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import usco.edu.co.SGML.model.dto.InsumoConsumidoDTO;
import usco.edu.co.SGML.model.dto.OrdenTrabajoDTO;
import usco.edu.co.SGML.model.entity.OrdenTrabajo;
import usco.edu.co.SGML.model.dto.ChecklistCorrectivoItemDTO;
import usco.edu.co.SGML.model.entity.ChecklistCorrectivoItem;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OrdenTrabajoMapper {

    private final InsumoConsumidoMapper insumoConsumidoMapper;
    private final ChecklistCorrectivoItemMapper checklistMapper;

    public OrdenTrabajoDTO toDTO(OrdenTrabajo o) {
        OrdenTrabajoDTO dto = new OrdenTrabajoDTO();
        dto.setId(o.getId());
        dto.setTicketId(o.getTicket() != null ? o.getTicket().getId() : null);
        dto.setResponsableId(o.getResponsable() != null ? o.getResponsable().getId() : null);
        dto.setFechaProgramada(o.getFechaProgramada());
        dto.setFechaCierre(o.getFechaCierre());
        dto.setEstado(o.getEstado());
        List<InsumoConsumidoDTO> insumos = o.getInsumos().stream().map(insumoConsumidoMapper::toDTO).collect(Collectors.toList());
        dto.setInsumos(insumos);
        dto.setTiempoInicio(o.getTiempoInicio());
        dto.setTiempoFin(o.getTiempoFin());
        dto.setEstado(o.getEstado());
        List<ChecklistCorrectivoItemDTO> checklist = o.getChecklist().stream().map(checklistMapper::toDTO).collect(Collectors.toList());
        dto.setChecklist(checklist);
        return dto;
    }
}

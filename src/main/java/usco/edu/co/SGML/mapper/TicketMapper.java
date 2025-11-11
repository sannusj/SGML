package usco.edu.co.SGML.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.EvidenciaDTO;
import usco.edu.co.SGML.model.dto.TicketDTO;
import usco.edu.co.SGML.model.entity.Ticket;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TicketMapper {

    private final EvidenciaMapper evidenciaMapper;

    public TicketDTO toDTO(Ticket ticket) {
        TicketDTO dto = new TicketDTO();
        dto.setId(ticket.getId());
        dto.setTitulo(ticket.getTitulo());
        dto.setDescripcion(ticket.getDescripcion());
        dto.setEstado(ticket.getEstado());
        dto.setPrioridad(ticket.getPrioridad());
        dto.setCreadorId(ticket.getCreador() != null ? ticket.getCreador().getId() : null);
        dto.setAsignadoId(ticket.getAsignadoA() != null ? ticket.getAsignadoA().getId() : null);
        dto.setActivoId(ticket.getActivo() != null ? ticket.getActivo().getId() : null);
        dto.setEspacioId(ticket.getEspacio() != null ? ticket.getEspacio().getId() : null);
        dto.setFechaCreacion(ticket.getFechaCreacion());
        dto.setFechaActualizacion(ticket.getFechaActualizacion());
        dto.setCodigo(ticket.getCodigo());
        dto.setCategoria(ticket.getCategoria());
        dto.setDependenciaId(ticket.getDependencia() != null ? ticket.getDependencia().getId() : null);
        List<EvidenciaDTO> evs = ticket.getEvidencias().stream()
                .map(evidenciaMapper::toDTO)
                .collect(Collectors.toList());
        dto.setEvidencias(evs);
        return dto;
    }
}

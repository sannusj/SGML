package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.EvidenciaDTO;
import usco.edu.co.SGML.model.entity.Evidencia;

@Component
public class EvidenciaMapper {
    public EvidenciaDTO toDTO(Evidencia e) {
        EvidenciaDTO dto = new EvidenciaDTO();
        dto.setId(e.getId());
        dto.setTicketId(e.getTicket() != null ? e.getTicket().getId() : null);
        dto.setUrlArchivo(e.getUrlArchivo());
        dto.setTipo(e.getTipo());
        dto.setFechaSubida(e.getFechaSubida());
        return dto;
    }
}


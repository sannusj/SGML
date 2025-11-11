package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.NotificacionDTO;
import usco.edu.co.SGML.model.entity.Notificacion;

@Component
public class NotificacionMapper {
    public NotificacionDTO toDTO(Notificacion n) {
        NotificacionDTO dto = new NotificacionDTO();
        dto.setId(n.getId());
        dto.setUsuarioId(n.getUsuario() != null ? n.getUsuario().getId() : null);
        dto.setMensaje(n.getMensaje());
        dto.setLeida(n.isLeida());
        dto.setFecha(n.getFecha());
        return dto;
    }
}

package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class NotificacionDTO {
    private Long id;
    private Long usuarioId;
    private String mensaje;
    private boolean leida;
    private LocalDateTime fecha;
}


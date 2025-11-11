package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FeedbackDTO {
    private Long id;
    private Long ticketId;
    private Integer calificacion;
    private String comentario;
    private LocalDateTime fecha;
}


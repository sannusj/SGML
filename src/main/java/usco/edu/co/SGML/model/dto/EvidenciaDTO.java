package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EvidenciaDTO {
    private Long id;
    private Long ticketId;
    private String urlArchivo;
    private String tipo;
    private LocalDateTime fechaSubida;
}


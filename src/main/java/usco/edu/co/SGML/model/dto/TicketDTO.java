package usco.edu.co.SGML.model.dto;

import lombok.Data;
import usco.edu.co.SGML.model.enums.Prioridad;
import usco.edu.co.SGML.model.enums.TicketState;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TicketDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private TicketState estado;
    private Prioridad prioridad;
    private Long creadorId;
    private Long asignadoId;
    private Long activoId;
    private Long espacioId;
    private Long dependenciaId;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private List<EvidenciaDTO> evidencias;
    private String codigo;
    private usco.edu.co.SGML.model.enums.CategoriaTicket categoria;
}

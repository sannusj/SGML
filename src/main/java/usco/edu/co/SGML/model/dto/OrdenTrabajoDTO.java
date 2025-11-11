package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import usco.edu.co.SGML.model.dto.InsumoConsumidoDTO;
import usco.edu.co.SGML.model.dto.ChecklistCorrectivoItemDTO;

@Data
public class OrdenTrabajoDTO {
    private Long id;
    private Long ticketId;
    private Long responsableId;
    private LocalDate fechaProgramada;
    private LocalDate fechaCierre;
    private String estado;
    private LocalDateTime tiempoInicio;
    private LocalDateTime tiempoFin;
    private List<InsumoConsumidoDTO> insumos;
    private List<ChecklistCorrectivoItemDTO> checklist;
}

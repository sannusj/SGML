package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;
import usco.edu.co.SGML.model.dto.CheckListItemDTO;

@Data
public class PlanPreventivoDTO {
    private Long id;
    private Long activoId;
    private Integer frecuenciaDias;
    private LocalDate proximaFecha;
    private List<CheckListItemDTO> items;
}

package usco.edu.co.SGML.model.dto;

import lombok.Data;

@Data
public class CheckListItemDTO {
    private Long id;
    private Long planId;
    private String descripcion;
    private boolean obligatorio;
}


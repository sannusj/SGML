package usco.edu.co.SGML.model.dto;

import lombok.Data;

@Data
public class ChecklistCorrectivoItemDTO {
    private Long id;
    private String descripcion;
    private boolean obligatorio;
    private boolean cumplido;
    private String observacion;
}


package usco.edu.co.SGML.model.dto;

import lombok.Data;
import usco.edu.co.SGML.model.enums.EspacioTipo;

@Data
public class EspacioDTO {
    private Long id;
    private String nombre;
    private EspacioTipo tipo;
    private Long pisoId;
}


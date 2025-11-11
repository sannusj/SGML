package usco.edu.co.SGML.model.dto;

import lombok.Data;

@Data
public class ActivoDTO {
    private Long id;
    private String nombre;
    private String codigoInventario;
    private Long dependenciaId;
}

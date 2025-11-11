package usco.edu.co.SGML.model.dto;

import lombok.Data;

@Data
public class InsumoConsumidoDTO {
    private Long id;
    private String insumo;
    private Integer cantidad;
    private String observacion;
}


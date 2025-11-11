package usco.edu.co.SGML.model.dto.reportes;

import lombok.Data;

@Data
public class PreventivoReporteDTO {
    private long totalPlanes;
    private long proximos30Dias;
    private long vencidos;
}


package usco.edu.co.SGML.model.dto.reportes;

import lombok.Data;

@Data
public class OperarioReporteDTO {
    private Long operarioId;
    private long totalOrdenes;
    private long finalizadas;
    private long cerradas;
    private double horasPromedio;
}


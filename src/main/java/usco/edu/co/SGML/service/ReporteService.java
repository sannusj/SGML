package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.reportes.OperarioReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PreventivoReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PrioridadReporteDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ReporteService {
    OperarioReporteDTO reporteOperario(Long operarioId, LocalDateTime desde, LocalDateTime hasta);
    PreventivoReporteDTO reportePreventivos(LocalDate desde, LocalDate hasta);
    PrioridadReporteDTO reportePrioridad(LocalDateTime desde, LocalDateTime hasta);
}


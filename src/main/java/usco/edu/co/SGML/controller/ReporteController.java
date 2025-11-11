package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.reportes.OperarioReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PreventivoReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PrioridadReporteDTO;
import usco.edu.co.SGML.service.ReporteService;

import java.time.LocalDate;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR')")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/operario")
    public OperarioReporteDTO reporteOperario(@RequestParam Long operarioId,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return reporteService.reporteOperario(operarioId, desde, hasta);
    }

    @GetMapping("/preventivos")
    public PreventivoReporteDTO reportePreventivos(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return reporteService.reportePreventivos(desde, hasta);
    }

    @GetMapping("/prioridad")
    public PrioridadReporteDTO reportePrioridad(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime desde,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime hasta) {
        return reporteService.reportePrioridad(desde, hasta);
    }
}


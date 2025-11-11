package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.model.dto.reportes.OperarioReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PreventivoReporteDTO;
import usco.edu.co.SGML.model.dto.reportes.PrioridadReporteDTO;
import usco.edu.co.SGML.model.entity.OrdenTrabajo;
import usco.edu.co.SGML.model.enums.Prioridad;
import usco.edu.co.SGML.repository.OrdenTrabajoRepository;
import usco.edu.co.SGML.repository.PlanPreventivoRepository;
import usco.edu.co.SGML.repository.TicketRepository;
import usco.edu.co.SGML.service.ReporteService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteServiceImpl implements ReporteService {

    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final PlanPreventivoRepository planPreventivoRepository;
    private final TicketRepository ticketRepository;

    @Override
    public OperarioReporteDTO reporteOperario(Long operarioId, LocalDateTime desde, LocalDateTime hasta) {
        List<OrdenTrabajo> ots = ordenTrabajoRepository.findByResponsableIdAndTiempoInicioBetween(operarioId, desde, hasta);
        long total = ots.size();
        long finalizadas = ots.stream().filter(o -> "FINALIZADA".equalsIgnoreCase(o.getEstado())).count();
        long cerradas = ots.stream().filter(o -> "CERRADA".equalsIgnoreCase(o.getEstado())).count();
        double promedioHoras = ots.stream()
                .filter(o -> o.getTiempoInicio() != null && o.getTiempoFin() != null)
                .mapToLong(o -> Duration.between(o.getTiempoInicio(), o.getTiempoFin()).toHours())
                .average().orElse(0);
        OperarioReporteDTO dto = new OperarioReporteDTO();
        dto.setOperarioId(operarioId);
        dto.setTotalOrdenes(total);
        dto.setFinalizadas(finalizadas);
        dto.setCerradas(cerradas);
        dto.setHorasPromedio(promedioHoras);
        return dto;
    }

    @Override
    public PreventivoReporteDTO reportePreventivos(LocalDate desde, LocalDate hasta) {
        long total = planPreventivoRepository.count();
        long proximos = planPreventivoRepository.findAll().stream()
                .filter(p -> p.getProximaFecha() != null && !p.getProximaFecha().isBefore(desde) && !p.getProximaFecha().isAfter(hasta))
                .count();
        long vencidos = planPreventivoRepository.findAll().stream()
                .filter(p -> p.getProximaFecha() != null && p.getProximaFecha().isBefore(LocalDate.now()))
                .count();
        PreventivoReporteDTO dto = new PreventivoReporteDTO();
        dto.setTotalPlanes(total);
        dto.setProximos30Dias(proximos);
        dto.setVencidos(vencidos);
        return dto;
    }

    @Override
    public PrioridadReporteDTO reportePrioridad(LocalDateTime desde, LocalDateTime hasta) {
        PrioridadReporteDTO dto = new PrioridadReporteDTO();
        dto.setCritica(ticketRepository.countByPrioridadAndFechaCreacionBetween(Prioridad.CRITICA, desde, hasta));
        dto.setAlta(ticketRepository.countByPrioridadAndFechaCreacionBetween(Prioridad.ALTA, desde, hasta));
        dto.setMedia(ticketRepository.countByPrioridadAndFechaCreacionBetween(Prioridad.MEDIA, desde, hasta));
        dto.setBaja(ticketRepository.countByPrioridadAndFechaCreacionBetween(Prioridad.BAJA, desde, hasta));
        return dto;
    }
}


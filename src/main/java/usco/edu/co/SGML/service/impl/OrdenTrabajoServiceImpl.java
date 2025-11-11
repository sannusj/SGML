package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.mapper.OrdenTrabajoMapper;
import usco.edu.co.SGML.model.dto.OrdenTrabajoDTO;
import usco.edu.co.SGML.model.entity.ChecklistCorrectivoItem;
import usco.edu.co.SGML.model.entity.InsumoConsumido;
import usco.edu.co.SGML.model.entity.OrdenTrabajo;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.entity.User;
import usco.edu.co.SGML.repository.ChecklistCorrectivoItemRepository;
import usco.edu.co.SGML.repository.EvidenciaRepository;
import usco.edu.co.SGML.repository.InsumoConsumidoRepository;
import usco.edu.co.SGML.repository.OrdenTrabajoRepository;
import usco.edu.co.SGML.repository.TicketRepository;
import usco.edu.co.SGML.repository.UserRepository;
import usco.edu.co.SGML.service.NotificacionService;
import usco.edu.co.SGML.service.OrdenTrabajoService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrdenTrabajoServiceImpl implements OrdenTrabajoService {

    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final OrdenTrabajoMapper ordenTrabajoMapper;
    private final NotificacionService notificacionService;
    private final InsumoConsumidoRepository insumoConsumidoRepository;
    private final ChecklistCorrectivoItemRepository checklistRepository;
    private final EvidenciaRepository evidenciaRepository;

    @Override
    public OrdenTrabajoDTO programar(Long ticketId, LocalDate fechaProgramada, Long responsableId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket no encontrado"));
        User responsable = userRepository.findById(responsableId)
                .orElseThrow(() -> new IllegalArgumentException("Responsable no encontrado"));
        OrdenTrabajo ot = OrdenTrabajo.builder()
                .ticket(ticket)
                .responsable(responsable)
                .fechaProgramada(fechaProgramada)
                .estado("PROGRAMADA")
                .build();
        OrdenTrabajo saved = ordenTrabajoRepository.save(ot);
        // Notificar programación (separada del reagendamiento)
        notificacionService.notifyProgramacion(saved);
        return ordenTrabajoMapper.toDTO(saved);
    }

    public OrdenTrabajoDTO reagendar(Long ordenTrabajoId, LocalDate nuevaFecha) {
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        LocalDate anterior = ot.getFechaProgramada();
        ot.setFechaProgramada(nuevaFecha);
        OrdenTrabajo saved = ordenTrabajoRepository.save(ot);
        notificacionService.notifyReagendamiento(saved, anterior, nuevaFecha);
        return ordenTrabajoMapper.toDTO(saved);
    }

    @Override
    public OrdenTrabajoDTO iniciarEjecucion(Long ordenTrabajoId, LocalDateTime inicio) {
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        ot.setTiempoInicio(inicio != null ? inicio : LocalDateTime.now());
        ot.setEstado("EN_EJECUCION");
        return ordenTrabajoMapper.toDTO(ordenTrabajoRepository.save(ot));
    }

    @Override
    public OrdenTrabajoDTO finalizarEjecucion(Long ordenTrabajoId, LocalDateTime fin) {
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        ot.setTiempoFin(fin != null ? fin : LocalDateTime.now());
        if (ot.getTiempoInicio() == null) {
            ot.setTiempoInicio(ot.getTiempoFin()); // fallback
        }
        ot.setEstado("FINALIZADA");
        return ordenTrabajoMapper.toDTO(ordenTrabajoRepository.save(ot));
    }

    @Override
    public OrdenTrabajoDTO agregarInsumo(Long ordenTrabajoId, String insumo, Integer cantidad, String observacion) {
        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad debe ser positiva");
        }
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        InsumoConsumido ic = InsumoConsumido.builder()
                .ordenTrabajo(ot)
                .insumo(insumo)
                .cantidad(cantidad)
                .observacion(observacion)
                .build();
        insumoConsumidoRepository.save(ic);
        ot.getInsumos().add(ic);
        return ordenTrabajoMapper.toDTO(ordenTrabajoRepository.save(ot));
    }

    @Override
    public OrdenTrabajoDTO agregarChecklistItem(Long ordenTrabajoId, String descripcion, boolean obligatorio) {
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        ChecklistCorrectivoItem item = ChecklistCorrectivoItem.builder()
                .ordenTrabajo(ot)
                .descripcion(descripcion)
                .obligatorio(obligatorio)
                .cumplido(false)
                .build();
        checklistRepository.save(item);
        ot.getChecklist().add(item);
        return ordenTrabajoMapper.toDTO(ordenTrabajoRepository.save(ot));
    }

    @Override
    public OrdenTrabajoDTO marcarChecklistItem(Long itemId, boolean cumplido, String observacion) {
        ChecklistCorrectivoItem item = checklistRepository.findById(itemId)
                .orElseThrow(() -> new IllegalArgumentException("Ítem de checklist no encontrado"));
        item.setCumplido(cumplido);
        item.setObservacion(observacion);
        checklistRepository.save(item);
        return ordenTrabajoMapper.toDTO(item.getOrdenTrabajo());
    }

    @Override
    public OrdenTrabajoDTO cerrar(Long ordenTrabajoId) {
        OrdenTrabajo ot = ordenTrabajoRepository.findById(ordenTrabajoId)
                .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
        // Validar checklist completo si existe
        if (ot.getChecklist() != null && !ot.getChecklist().isEmpty()) {
            boolean completo = ot.getChecklist().stream().allMatch(ChecklistCorrectivoItem::isCumplido);
            if (!completo) {
                throw new IllegalStateException("No se puede cerrar la orden: checklist no está completo");
            }
        }
        // Validar evidencias del ticket
        if (ot.getTicket() == null || evidenciaRepository.findByTicketId(ot.getTicket().getId()).isEmpty()) {
            throw new IllegalStateException("No se puede cerrar la orden: se requiere al menos una evidencia");
        }
        // Validar tiempos
        if (ot.getTiempoInicio() == null || ot.getTiempoFin() == null) {
            throw new IllegalStateException("No se puede cerrar la orden: tiempos de ejecución incompletos");
        }
        ot.setEstado("CERRADA");
        ot.setFechaCierre(LocalDate.now());
        return ordenTrabajoMapper.toDTO(ordenTrabajoRepository.save(ot));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrdenTrabajoDTO> listPendientes() {
        return ordenTrabajoRepository.findAll().stream()
                .filter(o -> o.getFechaCierre() == null)
                .map(ordenTrabajoMapper::toDTO)
                .collect(Collectors.toList());
    }
}

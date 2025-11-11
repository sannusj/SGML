package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.model.entity.*;
import usco.edu.co.SGML.model.enums.RoleName;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.repository.NotificacionRepository;
import usco.edu.co.SGML.repository.UserRepository;
import usco.edu.co.SGML.service.NotificacionService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificacionServiceImpl implements NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UserRepository userRepository;

    @Override
    @Async
    public void notifyCreacion(Ticket ticket) {
        // Notifica al creador
        crear("Ticket creado: " + ticket.getTitulo(), ticket.getCreador());
        // Si ya viene asignado
        if (ticket.getAsignadoA() != null) {
            crear("Ticket asignado: " + ticket.getTitulo(), ticket.getAsignadoA());
        }
    }

    @Override
    @Async
    public void notifyAsignacion(Ticket ticket) {
        if (ticket.getAsignadoA() != null) {
            crear("Se te ha asignado el ticket: " + ticket.getTitulo(), ticket.getAsignadoA());
        }
    }

    @Override
    @Async
    public void notifyCambioEstado(Ticket ticket, TicketState from, TicketState to) {
        crear("Ticket '" + ticket.getTitulo() + "' cambió de " + from + " a " + to, ticket.getCreador());
        if (ticket.getAsignadoA() != null && !ticket.getAsignadoA().getId().equals(ticket.getCreador().getId())) {
            crear("Ticket '" + ticket.getTitulo() + "' cambió de " + from + " a " + to, ticket.getAsignadoA());
        }
    }

    @Override
    @Async
    public void notifySolicitudValidacionOCierre(Ticket ticket) {
        crear("Ticket listo para validación/cierre: " + ticket.getTitulo(), ticket.getCreador());
    }

    @Override
    @Async
    public void notifyReapertura(Ticket ticket) {
        crear("Ticket reabierto: " + ticket.getTitulo(), ticket.getCreador());
        if (ticket.getAsignadoA() != null) {
            crear("Ticket reabierto: " + ticket.getTitulo(), ticket.getAsignadoA());
        }
    }

    @Override
    @Async
    public void notifyProgramacion(OrdenTrabajo ot) {
        if (ot.getResponsable() != null) {
            crear("OrdenTrabajo programada para ticket " + ot.getTicket().getId() + " en fecha " + ot.getFechaProgramada(), ot.getResponsable());
        }
        if (ot.getTicket() != null && ot.getTicket().getCreador() != null) {
            crear("OrdenTrabajo programada para el " + ot.getFechaProgramada() + " (ticket: " + ot.getTicket().getTitulo() + ")", ot.getTicket().getCreador());
        }
    }

    @Override
    @Async
    public void notifyReagendamiento(OrdenTrabajo ot, LocalDate fechaAnterior, LocalDate nuevaFecha) {
        if (ot.getResponsable() != null) {
            crear("OrdenTrabajo reagendada para ticket " + ot.getTicket().getId() + " de " + fechaAnterior + " a " + nuevaFecha, ot.getResponsable());
        }
        if (ot.getTicket() != null && ot.getTicket().getCreador() != null) {
            crear("OrdenTrabajo reagendada de " + fechaAnterior + " a " + nuevaFecha + " (ticket: " + ot.getTicket().getTitulo() + ")", ot.getTicket().getCreador());
        }
    }

    @Override
    @Async
    public void notifyAvisoToUser(Long userId, String mensaje) {
        userRepository.findById(userId).ifPresent(u -> crear(mensaje, u));
    }

    @Override
    @Async
    public void notifyPreventivo(PlanPreventivo plan, List<User> destinatarios) {
        List<User> targets = new ArrayList<>();
        if (destinatarios != null && !destinatarios.isEmpty()) {
            targets.addAll(destinatarios);
        }
        if (plan.getActivo() != null && plan.getActivo().getResponsables() != null) {
            targets.addAll(plan.getActivo().getResponsables());
        }
        List<User> oficina = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleName.OFICINA_MANTENIMIENTO))
                .collect(Collectors.toList());
        targets.addAll(oficina);
        String msg = "Mantenimiento preventivo cercano para activo '" + (plan.getActivo() != null ? plan.getActivo().getNombre() : "?") +
                "' en fecha " + plan.getProximaFecha();
        targets.stream().distinct().forEach(u -> crear(msg, u));
    }

    private void crear(String mensaje, User usuario) {
        if (usuario == null) return;
        Notificacion n = Notificacion.builder()
                .usuario(usuario)
                .mensaje(mensaje)
                .leida(false)
                .fecha(LocalDateTime.now())
                .build();
        notificacionRepository.save(n);
    }
}

package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.entity.OrdenTrabajo;
import usco.edu.co.SGML.model.entity.PlanPreventivo;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.entity.User;
import usco.edu.co.SGML.model.enums.TicketState;

import java.time.LocalDate;
import java.util.List;

public interface NotificacionService {
    void notifyCreacion(Ticket ticket);
    void notifyAsignacion(Ticket ticket);
    void notifyCambioEstado(Ticket ticket, TicketState from, TicketState to);
    void notifySolicitudValidacionOCierre(Ticket ticket);
    void notifyReapertura(Ticket ticket);
    void notifyProgramacion(OrdenTrabajo ot); // nueva separación
    void notifyReagendamiento(OrdenTrabajo ot, LocalDate fechaAnterior, LocalDate nuevaFecha);
    void notifyAvisoToUser(Long userId, String mensaje);
    void notifyPreventivo(PlanPreventivo plan, List<User> destinatarios); // destinatarios sugeridos: responsable del activo + Oficina
}

package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.TicketCreateRequest;
import usco.edu.co.SGML.model.dto.TicketDTO;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.model.enums.Prioridad;

import java.util.List;

public interface TicketService {
    TicketDTO create(TicketCreateRequest request, String usernameCreador);
    TicketDTO updateState(Long ticketId, TicketState nuevoEstado, String usuario);
    List<TicketDTO> listByEstado(TicketState estado);
    List<TicketDTO> listAll();
    TicketDTO validate(Long ticketId, Prioridad prioridad, Long asignadoId, String usuarioValidador);
}

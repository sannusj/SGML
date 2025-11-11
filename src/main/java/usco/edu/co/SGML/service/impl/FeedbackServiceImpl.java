package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.model.dto.FeedbackDTO;
import usco.edu.co.SGML.model.entity.Feedback;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.repository.FeedbackRepository;
import usco.edu.co.SGML.repository.TicketRepository;
import usco.edu.co.SGML.service.FeedbackService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FeedbackServiceImpl implements FeedbackService {

    private final TicketRepository ticketRepository;
    private final FeedbackRepository feedbackRepository;

    @Override
    public FeedbackDTO submit(Long ticketId, Integer calificacion, String comentario, String usuario) {
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new IllegalArgumentException("Calificación debe ser entre 1 y 5");
        }
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket no encontrado"));
        // Permitir feedback cuando esté SOLUCIONADO o CERRADO
        if (!(ticket.getEstado() == TicketState.SOLUCIONADO || ticket.getEstado() == TicketState.CERRADO)) {
            throw new IllegalStateException("Solo se permite feedback para tickets solucionados o cerrados");
        }
        Feedback f = Feedback.builder()
                .ticket(ticket)
                .calificacion(calificacion)
                .comentario(comentario)
                .build();
        Feedback saved = feedbackRepository.save(f);
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FeedbackDTO> listByTicket(Long ticketId) {
        return feedbackRepository.findByTicketId(ticketId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    private FeedbackDTO toDTO(Feedback f) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(f.getId());
        dto.setTicketId(f.getTicket().getId());
        dto.setCalificacion(f.getCalificacion());
        dto.setComentario(f.getComentario());
        dto.setFecha(f.getFecha());
        return dto;
    }
}

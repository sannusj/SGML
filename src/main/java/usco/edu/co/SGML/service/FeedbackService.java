package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.FeedbackDTO;

import java.util.List;

public interface FeedbackService {
    FeedbackDTO submit(Long ticketId, Integer calificacion, String comentario, String usuario);
    List<FeedbackDTO> listByTicket(Long ticketId);
}


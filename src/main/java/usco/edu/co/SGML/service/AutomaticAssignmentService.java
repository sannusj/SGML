package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.entity.User;

import java.util.Optional;

public interface AutomaticAssignmentService {
    Optional<User> chooseOperario(Ticket ticket);
    void incrementCarga(User operario);
    void decrementCarga(User operario);
}


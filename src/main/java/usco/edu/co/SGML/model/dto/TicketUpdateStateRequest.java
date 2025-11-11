package usco.edu.co.SGML.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import usco.edu.co.SGML.model.enums.TicketState;

@Data
public class TicketUpdateStateRequest {
    @NotNull
    private Long ticketId;

    @NotNull
    private TicketState nuevoEstado;
}

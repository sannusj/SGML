package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.TicketCreateRequest;
import usco.edu.co.SGML.model.dto.TicketDTO;
import usco.edu.co.SGML.model.dto.FeedbackDTO;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.model.enums.Prioridad;
import usco.edu.co.SGML.service.TicketService;
import usco.edu.co.SGML.service.FeedbackService;

import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
@Validated
public class TicketController {

    private final TicketService ticketService;
    private final FeedbackService feedbackService;

    @PreAuthorize("hasAnyRole('ADMIN','SOLICITANTE','OFICINA_MANTENIMIENTO')")
    @PostMapping
    public ResponseEntity<TicketDTO> create(@RequestBody @Valid TicketCreateRequest request, Principal principal) {
        String username = principal != null ? principal.getName() : "anonymous";
        return ResponseEntity.ok(ticketService.create(request, username));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR')")
    @PostMapping("/{id}/validar")
    public ResponseEntity<TicketDTO> validar(@PathVariable("id") Long id,
                                             @RequestParam(required = false) Prioridad prioridad,
                                             @RequestParam(required = false) Long asignadoId,
                                             Principal principal) {
        String username = principal != null ? principal.getName() : "system";
        return ResponseEntity.ok(ticketService.validate(id, prioridad, asignadoId, username));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO')")
    @PatchMapping("/{id}/estado")
    public ResponseEntity<TicketDTO> updateState(@PathVariable Long id, @RequestParam TicketState nuevoEstado, Principal principal) {
        String username = principal != null ? principal.getName() : "system";
        return ResponseEntity.ok(ticketService.updateState(id, nuevoEstado, username));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO','SOLICITANTE')")
    @GetMapping
    public List<TicketDTO> listAll() {
        return ticketService.listAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO','SOLICITANTE')")
    @GetMapping("/estado/{estado}")
    public List<TicketDTO> listByEstado(@PathVariable TicketState estado) {
        return ticketService.listByEstado(estado);
    }

    // Feedback del solicitante
    @PreAuthorize("hasAnyRole('ADMIN','SOLICITANTE')")
    @PostMapping("/{id}/feedback")
    public ResponseEntity<FeedbackDTO> feedback(@PathVariable("id") Long ticketId,
                                                @RequestParam Integer calificacion,
                                                @RequestParam(required = false) String comentario,
                                                Principal principal) {
        String username = principal != null ? principal.getName() : "system";
        return ResponseEntity.ok(feedbackService.submit(ticketId, calificacion, comentario, username));
    }

    // Verificación por Oficina de Mantenimiento: cerrar o reabrir
    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO')")
    @PostMapping("/{id}/verificar")
    public ResponseEntity<TicketDTO> verificar(@PathVariable("id") Long ticketId,
                                               @RequestParam boolean aprobado,
                                               @RequestParam(required = false) String comentario,
                                               @RequestParam(required = false) Integer calificacion,
                                               Principal principal) {
        String username = principal != null ? principal.getName() : "system";
        if (calificacion != null) {
            feedbackService.submit(ticketId, calificacion, comentario, username);
        }
        TicketState target = aprobado ? TicketState.CERRADO : TicketState.REABIERTO;
        return ResponseEntity.ok(ticketService.updateState(ticketId, target, username));
    }
}

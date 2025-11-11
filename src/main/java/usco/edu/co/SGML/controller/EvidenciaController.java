package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.entity.Evidencia;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.repository.EvidenciaRepository;
import usco.edu.co.SGML.repository.TicketRepository;

import java.util.Map;

@RestController
@RequestMapping("/api/tickets/{ticketId}/evidencias")
@RequiredArgsConstructor
@Validated
public class EvidenciaController {

    private final TicketRepository ticketRepository;
    private final EvidenciaRepository evidenciaRepository;

    @PostMapping
    public ResponseEntity<?> agregar(@PathVariable Long ticketId, @RequestBody Map<String,String> body){
        Ticket t = ticketRepository.findById(ticketId).orElseThrow(() -> new IllegalArgumentException("Ticket no encontrado"));
        String url = body.get("urlArchivo");
        if(url == null || url.isBlank()){
            return ResponseEntity.badRequest().body("urlArchivo requerido");
        }
        Evidencia e = Evidencia.builder().ticket(t).urlArchivo(url).tipo(null).build();
        evidenciaRepository.save(e);
        return ResponseEntity.ok().build();
    }
}


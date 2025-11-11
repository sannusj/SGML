package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.OrdenTrabajoDTO;
import usco.edu.co.SGML.service.OrdenTrabajoService;
import usco.edu.co.SGML.service.impl.OrdenTrabajoServiceImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
@Validated
public class OrdenTrabajoController {

    private final OrdenTrabajoService ordenTrabajoService;
    private final OrdenTrabajoServiceImpl ordenTrabajoServiceImpl; // para reagendar temporalmente

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO')")
    @PostMapping("/programar")
    public ResponseEntity<OrdenTrabajoDTO> programar(
            @RequestParam Long ticketId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaProgramada,
            @RequestParam Long responsableId) {
        return ResponseEntity.ok(ordenTrabajoService.programar(ticketId, fechaProgramada, responsableId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO')")
    @PostMapping("/{id}/reagendar")
    public ResponseEntity<OrdenTrabajoDTO> reagendar(
            @PathVariable("id") Long ordenTrabajoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate nuevaFecha) {
        return ResponseEntity.ok(ordenTrabajoServiceImpl.reagendar(ordenTrabajoId, nuevaFecha));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/{id}/iniciar")
    public ResponseEntity<OrdenTrabajoDTO> iniciar(
            @PathVariable("id") Long ordenTrabajoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio) {
        return ResponseEntity.ok(ordenTrabajoService.iniciarEjecucion(ordenTrabajoId, inicio));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/{id}/finalizar")
    public ResponseEntity<OrdenTrabajoDTO> finalizar(
            @PathVariable("id") Long ordenTrabajoId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin) {
        return ResponseEntity.ok(ordenTrabajoService.finalizarEjecucion(ordenTrabajoId, fin));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/{id}/insumos")
    public ResponseEntity<OrdenTrabajoDTO> agregarInsumo(
            @PathVariable("id") Long ordenTrabajoId,
            @RequestParam String insumo,
            @RequestParam Integer cantidad,
            @RequestParam(required = false) String observacion) {
        return ResponseEntity.ok(ordenTrabajoService.agregarInsumo(ordenTrabajoId, insumo, cantidad, observacion));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/{id}/cerrar")
    public ResponseEntity<OrdenTrabajoDTO> cerrar(@PathVariable("id") Long ordenTrabajoId) {
        return ResponseEntity.ok(ordenTrabajoService.cerrar(ordenTrabajoId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO','SOLICITANTE')")
    @GetMapping("/pendientes")
    public List<OrdenTrabajoDTO> listPendientes() {
        return ordenTrabajoService.listPendientes();
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/{id}/checklist")
    public ResponseEntity<OrdenTrabajoDTO> agregarChecklistItem(
            @PathVariable("id") Long ordenTrabajoId,
            @RequestParam String descripcion,
            @RequestParam(defaultValue = "false") boolean obligatorio) {
        return ResponseEntity.ok(ordenTrabajoService.agregarChecklistItem(ordenTrabajoId, descripcion, obligatorio));
    }

    @PreAuthorize("hasAnyRole('ADMIN','JEFE_PROGRAMADOR','OFICINA_MANTENIMIENTO','OPERARIO')")
    @PostMapping("/checklist/{itemId}")
    public ResponseEntity<OrdenTrabajoDTO> marcarChecklistItem(
            @PathVariable Long itemId,
            @RequestParam boolean cumplido,
            @RequestParam(required = false) String observacion) {
        return ResponseEntity.ok(ordenTrabajoService.marcarChecklistItem(itemId, cumplido, observacion));
    }
}

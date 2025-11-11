package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.OrdenTrabajoDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.List;

public interface OrdenTrabajoService {
    OrdenTrabajoDTO programar(Long ticketId, LocalDate fechaProgramada, Long responsableId);
    OrdenTrabajoDTO cerrar(Long ordenTrabajoId);
    List<OrdenTrabajoDTO> listPendientes();

    OrdenTrabajoDTO iniciarEjecucion(Long ordenTrabajoId, LocalDateTime inicio);
    OrdenTrabajoDTO finalizarEjecucion(Long ordenTrabajoId, LocalDateTime fin);
    OrdenTrabajoDTO agregarInsumo(Long ordenTrabajoId, String insumo, Integer cantidad, String observacion);
    OrdenTrabajoDTO agregarChecklistItem(Long ordenTrabajoId, String descripcion, boolean obligatorio);
    OrdenTrabajoDTO marcarChecklistItem(Long itemId, boolean cumplido, String observacion);
}

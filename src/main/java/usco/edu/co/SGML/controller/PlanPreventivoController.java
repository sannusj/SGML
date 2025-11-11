package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.mapper.PlanPreventivoMapper;
import usco.edu.co.SGML.model.dto.PlanPreventivoDTO;
import usco.edu.co.SGML.model.entity.Activo;
import usco.edu.co.SGML.model.entity.PlanPreventivo;
import usco.edu.co.SGML.repository.ActivoRepository;
import usco.edu.co.SGML.repository.PlanPreventivoRepository;
import usco.edu.co.SGML.service.NotificacionService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/planes-preventivos")
@RequiredArgsConstructor
@Validated
public class PlanPreventivoController {

    private final PlanPreventivoRepository planPreventivoRepository;
    private final ActivoRepository activoRepository;
    private final PlanPreventivoMapper planPreventivoMapper;
    private final NotificacionService notificacionService;

    @PostMapping
    public ResponseEntity<PlanPreventivoDTO> create(@RequestParam Long activoId, @RequestBody @Valid PlanPreventivoDTO dto) {
        Activo activo = activoRepository.findById(activoId)
                .orElseThrow(() -> new IllegalArgumentException("Activo no encontrado"));
        PlanPreventivo p = PlanPreventivo.builder()
                .activo(activo)
                .frecuenciaDias(dto.getFrecuenciaDias())
                .proximaFecha(dto.getProximaFecha())
                .build();
        p = planPreventivoRepository.save(p);
        return ResponseEntity.ok(planPreventivoMapper.toDTO(p));
    }

    @GetMapping
    public List<PlanPreventivoDTO> listAll() {
        return planPreventivoRepository.findAll().stream()
                .map(planPreventivoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PostMapping("/{id}/reprogramar")
    public ResponseEntity<PlanPreventivoDTO> reprogramar(@PathVariable Long id,
                                                         @RequestParam LocalDate nuevaFecha,
                                                         @RequestParam String causa) {
        PlanPreventivo p = planPreventivoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Plan preventivo no encontrado"));
        LocalDate anterior = p.getProximaFecha();
        p.setUltimaReprogramacionFechaAnterior(anterior);
        p.setUltimaReprogramacionFechaNueva(nuevaFecha);
        p.setUltimaCausaReprogramacion(causa);
        p.setProximaFecha(nuevaFecha);
        PlanPreventivo saved = planPreventivoRepository.save(p);
        // Si reprograma a dentro de 3 días, avisar
        LocalDate hoy = LocalDate.now();
        if (nuevaFecha != null && !nuevaFecha.isBefore(hoy) && !nuevaFecha.isAfter(hoy.plusDays(3))) {
            notificacionService.notifyPreventivo(saved, List.of());
        }
        return ResponseEntity.ok(planPreventivoMapper.toDTO(saved));
    }
}

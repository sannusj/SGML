package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.ActivoDTO;
import usco.edu.co.SGML.service.ActivoService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/activos")
@RequiredArgsConstructor
@Validated
public class ActivoController {

    private final ActivoService activoService;

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR')")
    @PostMapping
    public ResponseEntity<ActivoDTO> create(@RequestBody @Valid ActivoDTO dto) {
        return ResponseEntity.ok(activoService.create(dto));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO','SOLICITANTE')")
    @GetMapping
    public List<ActivoDTO> listAll() {
        return activoService.listAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO','SOLICITANTE')")
    @GetMapping("/dependencia/{id}")
    public List<ActivoDTO> listByDependencia(@PathVariable("id") Long dependenciaId) {
        return activoService.listByDependencia(dependenciaId);
    }
}

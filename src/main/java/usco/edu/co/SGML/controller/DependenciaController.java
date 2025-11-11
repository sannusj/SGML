package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.DependenciaDTO;
import usco.edu.co.SGML.model.entity.Dependencia;
import usco.edu.co.SGML.repository.DependenciaRepository;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dependencias")
@RequiredArgsConstructor
@Validated
public class DependenciaController {

    private final DependenciaRepository dependenciaRepository;

    @PostMapping
    public ResponseEntity<DependenciaDTO> create(@RequestBody @Valid DependenciaDTO dto) {
        Dependencia d = Dependencia.builder()
                .nombre(dto.getNombre())
                .ubicacion(dto.getUbicacion())
                .build();
        d = dependenciaRepository.save(d);
        dto.setId(d.getId());
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public List<DependenciaDTO> listAll() {
        return dependenciaRepository.findAll().stream()
                .map(d -> {
                    DependenciaDTO dto = new DependenciaDTO();
                    dto.setId(d.getId());
                    dto.setNombre(d.getNombre());
                    dto.setUbicacion(d.getUbicacion());
                    return dto;
                })
                .collect(Collectors.toList());
    }
}


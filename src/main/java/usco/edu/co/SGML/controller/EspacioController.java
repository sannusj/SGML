package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.EspacioDTO;
import usco.edu.co.SGML.model.entity.Espacio;
import usco.edu.co.SGML.model.entity.Piso;
import usco.edu.co.SGML.model.enums.EspacioTipo;
import usco.edu.co.SGML.repository.EspacioRepository;
import usco.edu.co.SGML.repository.PisoRepository;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/espacios")
@RequiredArgsConstructor
@Validated
public class EspacioController {

    private final EspacioRepository espacioRepository;
    private final PisoRepository pisoRepository;

    @GetMapping
    public List<EspacioDTO> listAll(){
        return espacioRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @PostMapping
    public ResponseEntity<EspacioDTO> create(@RequestParam Long pisoId,
                                             @RequestParam String nombre,
                                             @RequestParam EspacioTipo tipo){
        Piso piso = pisoRepository.findById(pisoId).orElseThrow(() -> new IllegalArgumentException("Piso no encontrado"));
        Espacio e = espacioRepository.save(Espacio.builder().piso(piso).nombre(nombre).tipo(tipo).build());
        return ResponseEntity.ok(toDTO(e));
    }

    private EspacioDTO toDTO(Espacio e){
        EspacioDTO dto = new EspacioDTO();
        dto.setId(e.getId());
        dto.setNombre(e.getNombre());
        dto.setTipo(e.getTipo());
        dto.setPisoId(e.getPiso()!=null ? e.getPiso().getId() : null);
        return dto;
    }
}

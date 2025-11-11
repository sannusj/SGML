package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.mapper.ActivoMapper;
import usco.edu.co.SGML.model.dto.ActivoDTO;
import usco.edu.co.SGML.model.entity.Activo;
import usco.edu.co.SGML.model.entity.Dependencia;
import usco.edu.co.SGML.repository.ActivoRepository;
import usco.edu.co.SGML.repository.DependenciaRepository;
import usco.edu.co.SGML.service.ActivoService;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ActivoServiceImpl implements ActivoService {

    private final ActivoRepository activoRepository;
    private final DependenciaRepository dependenciaRepository;
    private final ActivoMapper activoMapper;

    @Override
    public ActivoDTO create(ActivoDTO dto) {
        Dependencia dep = null;
        if (dto.getDependenciaId() != null) {
            dep = dependenciaRepository.findById(dto.getDependenciaId())
                    .orElseThrow(() -> new IllegalArgumentException("Dependencia no encontrada"));
        }
        Activo activo = Activo.builder()
                .nombre(dto.getNombre())
                .codigoInventario(dto.getCodigoInventario())
                .dependencia(dep)
                .build();
        Activo saved = activoRepository.save(activo);
        return activoMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivoDTO> listAll() {
        return activoRepository.findAll().stream().map(activoMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActivoDTO> listByDependencia(Long dependenciaId) {
        return activoRepository.findByDependenciaId(dependenciaId).stream().map(activoMapper::toDTO).collect(Collectors.toList());
    }
}

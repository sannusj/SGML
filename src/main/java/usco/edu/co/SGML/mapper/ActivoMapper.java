package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.ActivoDTO;
import usco.edu.co.SGML.model.entity.Activo;

@Component
public class ActivoMapper {
    public ActivoDTO toDTO(Activo a) {
        ActivoDTO dto = new ActivoDTO();
        dto.setId(a.getId());
        dto.setNombre(a.getNombre());
        dto.setCodigoInventario(a.getCodigoInventario());
        dto.setDependenciaId(a.getDependencia() != null ? a.getDependencia().getId() : null);
        return dto;
    }
}


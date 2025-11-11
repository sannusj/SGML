package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.ActivoDTO;
import java.util.List;

public interface ActivoService {
    ActivoDTO create(ActivoDTO dto);
    List<ActivoDTO> listAll();
    List<ActivoDTO> listByDependencia(Long dependenciaId);
}

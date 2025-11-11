package usco.edu.co.SGML.mapper;

import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.dto.InsumoConsumidoDTO;
import usco.edu.co.SGML.model.entity.InsumoConsumido;

@Component
public class InsumoConsumidoMapper {
    public InsumoConsumidoDTO toDTO(InsumoConsumido i) {
        InsumoConsumidoDTO dto = new InsumoConsumidoDTO();
        dto.setId(i.getId());
        dto.setInsumo(i.getInsumo());
        dto.setCantidad(i.getCantidad());
        dto.setObservacion(i.getObservacion());
        return dto;
    }
}


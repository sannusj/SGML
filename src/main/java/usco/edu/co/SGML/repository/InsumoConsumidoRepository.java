package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.InsumoConsumido;

import java.util.List;

public interface InsumoConsumidoRepository extends JpaRepository<InsumoConsumido, Long> {
    List<InsumoConsumido> findByOrdenTrabajoId(Long ordenTrabajoId);
}


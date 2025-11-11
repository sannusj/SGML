package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.Activo;
import java.util.List;

public interface ActivoRepository extends JpaRepository<Activo, Long> {
    List<Activo> findByDependenciaId(Long dependenciaId);
}

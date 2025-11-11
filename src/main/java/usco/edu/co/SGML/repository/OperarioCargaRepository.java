package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.OperarioCarga;

import java.util.Optional;

public interface OperarioCargaRepository extends JpaRepository<OperarioCarga, Long> {
    Optional<OperarioCarga> findByOperario(usco.edu.co.SGML.model.entity.User operario);
    Optional<OperarioCarga> findByOperarioId(Long operarioId);
}

package usco.edu.co.SGML.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import usco.edu.co.SGML.model.entity.PerfilOperario;
import usco.edu.co.SGML.model.entity.User;

import java.util.Optional;

public interface PerfilOperarioRepository extends JpaRepository<PerfilOperario, Long> {
    Optional<PerfilOperario> findByOperario(User operario);
}


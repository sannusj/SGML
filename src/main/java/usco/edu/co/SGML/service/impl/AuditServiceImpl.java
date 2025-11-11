package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.model.entity.Audit;
import usco.edu.co.SGML.repository.AuditRepository;
import usco.edu.co.SGML.service.AuditService;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditServiceImpl implements AuditService {

    private final AuditRepository auditRepository;

    @Override
    @Async
    public void log(String entidad, Long entidadId, String accion, String usuario) {
        Audit a = Audit.builder()
                .entidad(entidad)
                .entidadId(entidadId)
                .accion(accion)
                .usuario(usuario)
                .build();
        auditRepository.save(a);
    }
}


package usco.edu.co.SGML.service;

public interface AuditService {
    void log(String entidad, Long entidadId, String accion, String usuario);
}


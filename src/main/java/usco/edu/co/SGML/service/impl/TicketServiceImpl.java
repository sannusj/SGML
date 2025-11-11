package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.mapper.TicketMapper;
import usco.edu.co.SGML.model.dto.TicketCreateRequest;
import usco.edu.co.SGML.model.dto.TicketDTO;
import usco.edu.co.SGML.model.entity.*;
import usco.edu.co.SGML.model.enums.RoleName;
import usco.edu.co.SGML.model.enums.TicketState;
import usco.edu.co.SGML.repository.*;
import usco.edu.co.SGML.service.AuditService;
import usco.edu.co.SGML.service.AutomaticAssignmentService;
import usco.edu.co.SGML.service.NotificacionService;
import usco.edu.co.SGML.service.TicketService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TicketServiceImpl implements TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final ActivoRepository activoRepository;
    private final TicketMapper ticketMapper;
    private final NotificacionService notificacionService;
    private final EspacioRepository espacioRepository;
    private final AutomaticAssignmentService automaticAssignmentService;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final AuditService auditService;
    private final EvidenciaRepository evidenciaRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final TicketSequenceRepository ticketSequenceRepository;
    private final DependenciaRepository dependenciaRepository;

    private static final Set<TicketState> WAIT_STATES = Set.of(
            TicketState.EN_ESPERA_USUARIO,
            TicketState.EN_ESPERA_INSUMOS,
            TicketState.EN_ESPERA_TERCERO
    );

    // Mapa de transiciones permitidas
    private static final Map<TicketState, Set<TicketState>> TRANSITIONS;
    static {
        Map<TicketState, Set<TicketState>> m = new EnumMap<>(TicketState.class);
        m.put(TicketState.NUEVO, Set.of(TicketState.EN_VALIDACION));
        m.put(TicketState.EN_VALIDACION, Set.of(TicketState.ASIGNADO, TicketState.EN_ESPERA_USUARIO));
        m.put(TicketState.ASIGNADO, union(Set.of(TicketState.EN_EJECUCION), WAIT_STATES));
        m.put(TicketState.EN_EJECUCION, union(Set.of(TicketState.SOLUCIONADO), WAIT_STATES));
        // Desde cualquier estado de espera: volver a ejecución, reasignar, o marcar solucionado
        WAIT_STATES.forEach(ws -> m.put(ws, union(Set.of(TicketState.EN_EJECUCION, TicketState.ASIGNADO, TicketState.SOLUCIONADO), WAIT_STATES)));
        m.put(TicketState.SOLUCIONADO, Set.of(TicketState.CERRADO, TicketState.REABIERTO));
        m.put(TicketState.CERRADO, Set.of(TicketState.REABIERTO));
        m.put(TicketState.REABIERTO, Set.of(TicketState.EN_VALIDACION, TicketState.ASIGNADO));
        TRANSITIONS = Collections.unmodifiableMap(m);
    }

    private static Set<TicketState> union(Set<TicketState> base, Set<TicketState> extra) {
        Set<TicketState> r = new HashSet<>(base);
        r.addAll(extra);
        return r;
    }

    private synchronized long getNextSequence(int year){
        TicketSequence seq = ticketSequenceRepository.findByYear(year);
        if(seq == null){
            seq = TicketSequence.builder().year(year).nextValue(1L).build();
        }
        long value = seq.getNextValue();
        seq.setNextValue(value + 1);
        ticketSequenceRepository.save(seq);
        return value;
    }

    @Override
    public TicketDTO create(TicketCreateRequest request, String usernameCreador) {
        User creador = userRepository.findByUsername(usernameCreador)
                .orElseThrow(() -> new IllegalArgumentException("Creador no encontrado"));
        Activo activo = null;
        if (request.getActivoId() != null) {
            activo = activoRepository.findById(request.getActivoId())
                    .orElseThrow(() -> new IllegalArgumentException("Activo no encontrado"));
        }
        Espacio espacio;
        if (request.getEspacioId() != null) {
            espacio = espacioRepository.findById(request.getEspacioId())
                    .orElseThrow(() -> new IllegalArgumentException("Espacio no encontrado"));
        } else {
            espacio = espacioRepository.findAll().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No hay espacios disponibles. Cree uno antes de registrar tickets."));
        }
        Dependencia dependencia = null;
        if (request.getDependenciaId() != null) {
            dependencia = dependenciaRepository.findById(request.getDependenciaId())
                    .orElseThrow(() -> new IllegalArgumentException("Dependencia no encontrada"));
        }
        User asignado = null;
        if (request.getAsignadoId() != null) {
            asignado = userRepository.findById(request.getAsignadoId())
                    .orElseThrow(() -> new IllegalArgumentException("Usuario asignado no existe"));
        }
        LocalDate hoy = LocalDate.now();
        int anio = hoy.getYear();
        long consecutivo = getNextSequence(anio);
        String codigo = String.format("T-%d-%05d", anio, consecutivo);
        Ticket ticket = Ticket.builder()
                .codigo(codigo)
                .categoria(request.getCategoria())
                .titulo(request.getTitulo())
                .descripcion(request.getDescripcion())
                .prioridad(request.getPrioridad())
                .creador(creador)
                .asignadoA(asignado)
                .activo(activo)
                .espacio(espacio)
                .dependencia(dependencia)
                .estado(TicketState.NUEVO)
                .build();

        Ticket saved = ticketRepository.save(ticket);
        notificacionService.notifyCreacion(saved);
        if (saved.getAsignadoA() != null) {
            notificacionService.notifyAsignacion(saved);
        }
        return ticketMapper.toDTO(saved);
    }

    @Override
    public TicketDTO updateState(Long ticketId, TicketState nuevoEstado, String usuario) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket no encontrado"));
        TicketState actual = ticket.getEstado();
        if (nuevoEstado == actual) {
            return ticketMapper.toDTO(ticket);
        }
        if (!isTransitionAllowed(actual, nuevoEstado)) {
            throw new IllegalStateException("Transición no permitida de " + actual + " a " + nuevoEstado);
        }
        // Seguridad interna por transición
        User solicitante = userRepository.findByUsername(usuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + usuario));
        ensureAuthorizationForTransition(solicitante, ticket, actual, nuevoEstado);

        // Reglas adicionales: espera/cierre/reapertura
        if (WAIT_STATES.contains(nuevoEstado) && !(actual == TicketState.ASIGNADO || actual == TicketState.EN_EJECUCION || WAIT_STATES.contains(actual))) {
            throw new IllegalStateException("Solo se puede pasar a un estado de espera desde ASIGNADO, EN_EJECUCION o ya en espera");
        }
        if (nuevoEstado == TicketState.CERRADO && actual != TicketState.SOLUCIONADO) {
            throw new IllegalStateException("Solo se puede cerrar un ticket desde SOLUCIONADO");
        }
        if (nuevoEstado == TicketState.REABIERTO && !(actual == TicketState.CERRADO || actual == TicketState.SOLUCIONADO)) {
            throw new IllegalStateException("Solo se puede reabrir un ticket cerrado o solucionado");
        }
        if (nuevoEstado == TicketState.SOLUCIONADO) {
            var evidencias = evidenciaRepository.findByTicketId(ticket.getId());
            if (evidencias == null || evidencias.isEmpty()) {
                throw new IllegalStateException("Para marcar SOLUCIONADO se requiere al menos una evidencia adjunta");
            }
            ordenTrabajoRepository.findByTicketId(ticket.getId()).ifPresent(ot -> {
                var items = ot.getChecklist();
                if (items != null && !items.isEmpty()) {
                    boolean completo = items.stream().allMatch(ChecklistCorrectivoItem::isCumplido);
                    if (!completo) {
                        throw new IllegalStateException("Checklist de la orden no está completo");
                    }
                }
            });
        }

        ticket.setEstado(nuevoEstado);
        Ticket saved = ticketRepository.save(ticket);
        if (ticket.getAsignadoA() != null && (nuevoEstado == TicketState.SOLUCIONADO || nuevoEstado == TicketState.CERRADO)) {
            automaticAssignmentService.decrementCarga(ticket.getAsignadoA());
        }
        // Notificaciones (asíncronas)
        notificacionService.notifyCambioEstado(saved, actual, nuevoEstado);
        if (nuevoEstado == TicketState.SOLUCIONADO) {
            notificacionService.notifySolicitudValidacionOCierre(saved);
        }
        if (nuevoEstado == TicketState.REABIERTO) {
            notificacionService.notifyReapertura(saved);
        }
        if (WAIT_STATES.contains(nuevoEstado)) {
            notificacionService.notifyCambioEstado(saved, actual, nuevoEstado);
        }

        ticketHistoryRepository.save(TicketHistory.builder()
                .ticket(saved)
                .estadoAnterior(actual)
                .estadoNuevo(nuevoEstado)
                .usuario(usuario)
                .motivo(null)
                .build());
        if (nuevoEstado == TicketState.REABIERTO) {
            auditService.log("Ticket", saved.getId(), "REAPERTURA", usuario);
        }
        if (nuevoEstado == TicketState.CERRADO) {
            auditService.log("Ticket", saved.getId(), "CIERRE", usuario);
        }

        return ticketMapper.toDTO(saved);
    }

    private void ensureAuthorizationForTransition(User actor, Ticket ticket, TicketState from, TicketState to) {
        boolean isAdmin = hasRole(actor, RoleName.ADMIN);
        if (isAdmin) return;
        switch (to) {
            case EN_VALIDACION -> {
                if (!hasRole(actor, RoleName.OFICINA_MANTENIMIENTO))
                    throw new SecurityException("Solo Oficina de Mantenimiento puede validar");
            }
            case ASIGNADO -> {
                if (!(hasRole(actor, RoleName.JEFE_PROGRAMADOR) || hasRole(actor, RoleName.OFICINA_MANTENIMIENTO)))
                    throw new SecurityException("Solo Jefe Programador u Oficina pueden asignar");
            }
            case EN_EJECUCION -> {
                if (hasRole(actor, RoleName.OPERARIO)) {
                    if (ticket.getAsignadoA() == null || !Objects.equals(ticket.getAsignadoA().getId(), actor.getId()))
                        throw new SecurityException("Solo el operario asignado puede iniciar ejecución");
                } else {
                    throw new SecurityException("Solo el operario asignado puede iniciar ejecución");
                }
            }
            case SOLUCIONADO -> {
                if (!(hasRole(actor, RoleName.OPERARIO) && ticket.getAsignadoA() != null && Objects.equals(ticket.getAsignadoA().getId(), actor.getId())))
                    throw new SecurityException("Solo el operario asignado puede marcar como solucionado");
            }
            case CERRADO -> {
                if (!hasRole(actor, RoleName.OFICINA_MANTENIMIENTO))
                    throw new SecurityException("Solo Oficina de Mantenimiento puede cerrar");
            }
            case REABIERTO -> {
                if (!hasRole(actor, RoleName.OFICINA_MANTENIMIENTO))
                    throw new SecurityException("Solo Oficina de Mantenimiento puede reabrir");
            }
            default -> {
                if (WAIT_STATES.contains(to)) {
                    if (hasRole(actor, RoleName.OPERARIO)) {
                        if (ticket.getAsignadoA() == null || !Objects.equals(ticket.getAsignadoA().getId(), actor.getId()))
                            throw new SecurityException("Solo el operario asignado puede poner en espera");
                    } else if (!hasRole(actor, RoleName.OFICINA_MANTENIMIENTO)) {
                        throw new SecurityException("Transición a espera no autorizada para el rol");
                    }
                }
            }
        }
    }

    private boolean hasRole(User user, RoleName role) {
        return user.getRoles().stream().anyMatch(r -> r.getName() == role);
    }

    private boolean isTransitionAllowed(TicketState from, TicketState to) {
        return TRANSITIONS.getOrDefault(from, Collections.emptySet()).contains(to);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketDTO> listByEstado(TicketState estado) {
        return ticketRepository.findByEstado(estado).stream().map(ticketMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketDTO> listAll() {
        return ticketRepository.findAll().stream().map(ticketMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public TicketDTO validate(Long ticketId, usco.edu.co.SGML.model.enums.Prioridad prioridad, Long asignadoId, String usuarioValidador) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket no encontrado"));
        TicketState estadoAnterior = ticket.getEstado();
        if (!(estadoAnterior == TicketState.NUEVO || estadoAnterior == TicketState.REABIERTO)) {
            throw new IllegalStateException("Solo se puede validar un ticket en estado NUEVO o REABIERTO");
        }
        if (prioridad != null) {
            ticket.setPrioridad(prioridad);
        } else if (ticket.getPrioridad() == null) {
            ticket.setPrioridad(usco.edu.co.SGML.model.enums.Prioridad.MEDIA);
        }
        ticket.setEstado(TicketState.EN_VALIDACION);
        User asignado = null;
        if (asignadoId != null) {
            asignado = userRepository.findById(asignadoId)
                    .orElseThrow(() -> new IllegalArgumentException("Usuario asignado no existe"));
        } else {
            asignado = automaticAssignmentService.chooseOperario(ticket).orElse(null);
        }
        if (asignado != null) {
            ticket.setAsignadoA(asignado);
            ticket.setEstado(TicketState.ASIGNADO);
            notificacionService.notifyAsignacion(ticket);
            automaticAssignmentService.incrementCarga(asignado);
        }
        Ticket saved = ticketRepository.save(ticket);
        // Historia
        ticketHistoryRepository.save(TicketHistory.builder()
                .ticket(saved)
                .estadoAnterior(estadoAnterior)
                .estadoNuevo(saved.getEstado())
                .usuario(usuarioValidador)
                .motivo("Validación de ticket")
                .build());
        // Auditoría si hubo asignación
        if (asignado != null) {
            auditService.log("Ticket", saved.getId(), "ASIGNACION", usuarioValidador);
        }
        notificacionService.notifyCambioEstado(saved, estadoAnterior, saved.getEstado());
        return ticketMapper.toDTO(saved);
    }
}

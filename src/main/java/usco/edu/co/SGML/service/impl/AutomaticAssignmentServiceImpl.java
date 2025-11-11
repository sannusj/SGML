package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.model.entity.User;
import usco.edu.co.SGML.model.entity.Role;
import usco.edu.co.SGML.model.entity.Ticket;
import usco.edu.co.SGML.model.entity.Sede;
import usco.edu.co.SGML.model.entity.PerfilOperario;
import usco.edu.co.SGML.model.entity.OperarioCarga;
import usco.edu.co.SGML.model.enums.RoleName;
import usco.edu.co.SGML.repository.OperarioCargaRepository;
import usco.edu.co.SGML.repository.PerfilOperarioRepository;
import usco.edu.co.SGML.repository.RoleRepository;
import usco.edu.co.SGML.repository.UserRepository;
import usco.edu.co.SGML.service.AutomaticAssignmentService;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AutomaticAssignmentServiceImpl implements AutomaticAssignmentService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PerfilOperarioRepository perfilOperarioRepository;
    private final OperarioCargaRepository operarioCargaRepository;

    @Override
    public Optional<User> chooseOperario(Ticket ticket) {
        Role operarioRole = roleRepository.findByName(RoleName.OPERARIO).orElse(null);
        if (operarioRole == null) return Optional.empty();

        List<User> operarios = userRepository.findAll().stream()
                .filter(u -> u.getRoles().stream().anyMatch(r -> r.getName() == RoleName.OPERARIO))
                .collect(Collectors.toList());
        if (operarios.isEmpty()) return Optional.empty();

        // Mapear perfiles por id de operario
        Map<Long, PerfilOperario> perfiles = perfilOperarioRepository.findAll().stream()
                .filter(p -> p.getOperario() != null)
                .collect(Collectors.toMap(p -> p.getOperario().getId(), p -> p));

        // Carga actual por operario
        Map<Long, OperarioCarga> cargas = operarioCargaRepository.findAll().stream()
                .filter(c -> c.getOperario() != null)
                .collect(Collectors.toMap(c -> c.getOperario().getId(), c -> c));

        // Calcular score por menor carga y cercanía a sede principal
        User mejor = null;
        int mejorScore = Integer.MAX_VALUE;
        for (User op : operarios) {
            PerfilOperario perfil = perfiles.get(op.getId());
            if (perfil == null) continue; // requiere perfil
            // verificar habilidad
            if (!perfil.getHabilidades().contains(ticket.getCategoria())) continue;
            int carga = cargas.getOrDefault(op.getId(), OperarioCarga.builder().ticketsActivos(0).operario(op).build()).getTicketsActivos();
            int penalidadSede = 0;
            if (perfil.getSedePrincipal() != null && ticket.getEspacio() != null) {
                Sede sedeTicket = ticket.getEspacio().getPiso().getBloque().getSede();
                if (sedeTicket != null && !sedeTicket.getId().equals(perfil.getSedePrincipal().getId())) {
                    penalidadSede = 5; // penalidad si no es su sede principal
                }
            }
            int score = carga + penalidadSede;
            if (score < mejorScore) {
                mejorScore = score;
                mejor = op;
            }
        }
        return Optional.ofNullable(mejor);
    }

    @Override
    public void incrementCarga(User operario) {
        OperarioCarga carga = operarioCargaRepository.findByOperario(operario)
                .orElseGet(() -> operarioCargaRepository.save(OperarioCarga.builder().operario(operario).ticketsActivos(0).build()));
        carga.setTicketsActivos(carga.getTicketsActivos() + 1);
        operarioCargaRepository.save(carga);
    }

    @Override
    public void decrementCarga(User operario) {
        operarioCargaRepository.findByOperario(operario).ifPresent(c -> {
            c.setTicketsActivos(Math.max(0, c.getTicketsActivos() - 1));
            operarioCargaRepository.save(c);
        });
    }
}

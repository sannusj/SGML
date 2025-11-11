package usco.edu.co.SGML.init;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.entity.*;
import usco.edu.co.SGML.model.enums.*;
import usco.edu.co.SGML.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SedeRepository sedeRepository;
    private final BloqueRepository bloqueRepository;
    private final PisoRepository pisoRepository;
    private final EspacioRepository espacioRepository;
    private final DependenciaRepository dependenciaRepository;
    private final ActivoRepository activoRepository;
    private final PlanPreventivoRepository planPreventivoRepository;
    private final PerfilOperarioRepository perfilOperarioRepository;
    private final OperarioCargaRepository operarioCargaRepository;
    private final TicketRepository ticketRepository;
    private final EvidenciaRepository evidenciaRepository;
    private final OrdenTrabajoRepository ordenTrabajoRepository;
    private final ChecklistCorrectivoItemRepository checklistCorrectivoItemRepository;
    private final InsumoConsumidoRepository insumoConsumidoRepository;
    private final FeedbackRepository feedbackRepository;
    private final TicketSequenceRepository ticketSequenceRepository;

    @Override
    public void run(String... args) {
        // Crear roles si no existen
        for (RoleName rn : RoleName.values()) {
            roleRepository.findByName(rn).orElseGet(() -> roleRepository.save(Role.builder().name(rn).build()));
        }
        // Usuario admin con contraseña solicitada
        if (!userRepository.existsByUsername("admin")) {
            Role adminRole = roleRepository.findByName(RoleName.ADMIN).orElseThrow();
            User admin = User.builder()
                    .username("admin")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("Admin123!"))
                    .enabled(true)
                    .build();
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
        }
        // Usuario básico de pruebas 'user' con rol SOLICITANTE
        ensureUser("user","user@example.com","User123!", RoleName.SOLICITANTE);

        // Usuarios base adicionales (se mantienen)
        User oficina = ensureUser("oficina","oficina@example.com","oficina123", RoleName.OFICINA_MANTENIMIENTO);
        User programador = ensureUser("programador","programador@example.com","prog123", RoleName.JEFE_PROGRAMADOR);
        User operario = ensureUser("operario","operario@example.com","oper123", RoleName.OPERARIO);
        User solicitante = ensureUser("solicitante","solicitante@example.com","sol123", RoleName.SOLICITANTE);

        // Ubicación por defecto y referencia a espacio
        Espacio espacio = espacioRepository.findAll().stream().findFirst().orElseGet(() -> {
            Sede sede = sedeRepository.save(Sede.builder().nombre("Sede Principal").direccion("-").build());
            Bloque bloque = bloqueRepository.save(Bloque.builder().sede(sede).nombre("Bloque A").build());
            Piso piso = pisoRepository.save(Piso.builder().bloque(bloque).numero(1).build());
            return espacioRepository.save(Espacio.builder().piso(piso).nombre("Espacio Temporal").tipo(EspacioTipo.OTRO).build());
        });

        // Dependencia básica
        Dependencia dependencia = dependenciaRepository.findAll().stream().findFirst().orElseGet(() ->
                dependenciaRepository.save(Dependencia.builder().nombre("Dependencia Académica").ubicacion("Nivel 1").build()));

        // Activo opcional
        Activo activo = activoRepository.findAll().stream().findFirst().orElseGet(() ->
                activoRepository.save(Activo.builder().nombre("Aire Acondicionado Aula 101").codigoInventario("AA-101").dependencia(dependencia).build()));

        // Perfil Operario
        if (perfilOperarioRepository.count() == 0) {
            perfilOperarioRepository.save(PerfilOperario.builder()
                    .operario(operario)
                    .habilidades(Set.of(CategoriaTicket.AIRE_ACONDICIONADO, CategoriaTicket.RED_ELECTRICA))
                    .build());
        }
        // Operario carga inicial
        operarioCargaRepository.findByOperarioId(operario.getId()).orElseGet(() ->
                operarioCargaRepository.save(OperarioCarga.builder().operario(operario).ticketsActivos(0).build()));

        // Plan preventivo mínimo
        planPreventivoRepository.findAll().stream().findFirst().orElseGet(() -> {
            PlanPreventivo pp = PlanPreventivo.builder()
                    .activo(activo)
                    .frecuenciaDias(90)
                    .proximaFecha(LocalDate.now().plusDays(90))
                    .build();
            return planPreventivoRepository.save(pp);
        });

        // Secuencia de tickets año actual
        int year = LocalDate.now().getYear();
        if (!ticketSequenceRepository.existsById(year)) {
            ticketSequenceRepository.save(TicketSequence.builder().year(year).nextValue(1L).build());
        }

        // Ticket ejemplo si no hay
        if (ticketRepository.count() == 0) {
            String codigo = String.format("T-%d-%05d", year, 1L);
            Ticket t = Ticket.builder()
                    .codigo(codigo)
                    .categoria(CategoriaTicket.AIRE_ACONDICIONADO)
                    .titulo("Aire no enfría")
                    .descripcion("El equipo del aula 101 no está enfriando adecuadamente.")
                    .prioridad(Prioridad.ALTA)
                    .creador(solicitante)
                    .activo(activo)
                    .espacio(espacio)
                    .dependencia(dependencia)
                    .estado(TicketState.NUEVO)
                    .build();
            t = ticketRepository.save(t);
            evidenciaRepository.save(Evidencia.builder().ticket(t).urlArchivo("https://ejemplo/evidencia1.jpg").tipo("IMG").build());
            OrdenTrabajo ot = ordenTrabajoRepository.save(OrdenTrabajo.builder()
                    .ticket(t)
                    .responsable(operario)
                    .fechaProgramada(LocalDate.now().plusDays(1))
                    .estado("PROGRAMADA")
                    .build());
            checklistCorrectivoItemRepository.save(ChecklistCorrectivoItem.builder()
                    .ordenTrabajo(ot)
                    .descripcion("Verificar alimentación eléctrica")
                    .obligatorio(true)
                    .cumplido(false)
                    .build());
            insumoConsumidoRepository.save(InsumoConsumido.builder()
                    .ordenTrabajo(ot)
                    .insumo("Gas refrigerante R410")
                    .cantidad(1)
                    .observacion("Recarga parcial")
                    .build());
            feedbackRepository.save(Feedback.builder().ticket(t).calificacion(5).comentario("Atención inicial").fecha(LocalDateTime.now()).build());
        }
    }

    private User ensureUser(String username, String email, String rawPassword, RoleName roleName) {
        return userRepository.findByUsername(username).orElseGet(() -> {
            Role role = roleRepository.findByName(roleName).orElseThrow();
            User u = User.builder()
                    .username(username)
                    .email(email)
                    .password(passwordEncoder.encode(rawPassword))
                    .enabled(true)
                    .build();
            u.getRoles().add(role);
            return userRepository.save(u);
        });
    }
}

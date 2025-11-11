package usco.edu.co.SGML.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import usco.edu.co.SGML.model.entity.PlanPreventivo;
import usco.edu.co.SGML.repository.PlanPreventivoRepository;
import usco.edu.co.SGML.service.NotificacionService;

import java.time.LocalDate;
import java.util.List;

@Component
@EnableScheduling
@RequiredArgsConstructor
public class PreventivoNotifier {

    private final PlanPreventivoRepository planPreventivoRepository;
    private final NotificacionService notificacionService;

    // Revisa diariamente a las 8 AM
    @Scheduled(cron = "0 0 8 * * *")
    public void avisarPreventivos() {
        LocalDate hoy = LocalDate.now();
        LocalDate ventana = hoy.plusDays(3); // aviso con 3 días de anticipación
        List<PlanPreventivo> planes = planPreventivoRepository.findAll();
        planes.stream()
                .filter(p -> p.getProximaFecha() != null && !p.getProximaFecha().isBefore(hoy) && !p.getProximaFecha().isAfter(ventana))
                .forEach(p -> notificacionService.notifyPreventivo(p, List.of())); // delega cálculo de destinatarios
    }
}

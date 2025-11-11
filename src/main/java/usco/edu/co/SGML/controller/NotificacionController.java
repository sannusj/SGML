package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.mapper.NotificacionMapper;
import usco.edu.co.SGML.model.dto.NotificacionDTO;
import usco.edu.co.SGML.model.entity.Notificacion;
import usco.edu.co.SGML.model.entity.User;
import usco.edu.co.SGML.repository.NotificacionRepository;
import usco.edu.co.SGML.repository.UserRepository;
import usco.edu.co.SGML.service.NotificacionService;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@Validated
public class NotificacionController {

    private final NotificacionRepository notificacionRepository;
    private final UserRepository userRepository;
    private final NotificacionMapper notificacionMapper;
    private final NotificacionService notificacionService;

    @GetMapping("/no-leidas")
    public List<NotificacionDTO> listarNoLeidas(Principal principal) {
        User usuario = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        return notificacionRepository.findByUsuarioIdAndLeidaFalse(usuario.getId()).stream()
                .map(notificacionMapper::toDTO)
                .collect(Collectors.toList());
    }

    @PostMapping("/marcar-leidas")
    public ResponseEntity<Void> marcarLeidas(Principal principal) {
        User usuario = userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        List<Notificacion> noLeidas = notificacionRepository.findByUsuarioIdAndLeidaFalse(usuario.getId());
        noLeidas.forEach(n -> n.setLeida(true));
        notificacionRepository.saveAll(noLeidas);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/aviso")
    public ResponseEntity<Void> enviarAviso(@RequestParam Long userId, @RequestParam String mensaje) {
        notificacionService.notifyAvisoToUser(userId, mensaje);
        return ResponseEntity.ok().build();
    }
}

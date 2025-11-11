package usco.edu.co.SGML.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import usco.edu.co.SGML.model.dto.RegisterRequest;
import usco.edu.co.SGML.model.dto.UserDTO;
import usco.edu.co.SGML.model.enums.RoleName;
import usco.edu.co.SGML.service.UserService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@RequestBody @Valid RegisterRequest request) {
        return ResponseEntity.ok(userService.register(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO')")
    @GetMapping
    public List<UserDTO> listAll() {
        return userService.listAll();
    }

    @PreAuthorize("hasAnyRole('ADMIN','OFICINA_MANTENIMIENTO','JEFE_PROGRAMADOR','OPERARIO','SOLICITANTE')")
    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> findById(@PathVariable Long id) {
        return userService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/roles/{role}")
    public ResponseEntity<UserDTO> assignRole(@PathVariable Long id, @PathVariable RoleName role) {
        return ResponseEntity.ok(userService.assignRole(id, role));
    }
}

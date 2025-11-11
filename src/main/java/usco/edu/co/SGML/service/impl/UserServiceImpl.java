package usco.edu.co.SGML.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import usco.edu.co.SGML.mapper.UserMapper;
import usco.edu.co.SGML.model.dto.RegisterRequest;
import usco.edu.co.SGML.model.dto.UserDTO;
import usco.edu.co.SGML.model.entity.Role;
import usco.edu.co.SGML.model.entity.User;
import usco.edu.co.SGML.model.enums.RoleName;
import usco.edu.co.SGML.repository.RoleRepository;
import usco.edu.co.SGML.repository.UserRepository;
import usco.edu.co.SGML.service.UserService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserDTO register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("El username ya existe");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("El email ya existe");
        }
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .build();
        // Asignar rol USER por defecto
        Role userRole = roleRepository.findByName(RoleName.SOLICITANTE)
                .orElseGet(() -> roleRepository.save(Role.builder().name(RoleName.SOLICITANTE).build()));
        user.getRoles().add(userRole);
        User saved = userRepository.save(user);
        return userMapper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserDTO> findById(Long id) {
        return userRepository.findById(id).map(userMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDTO> listAll() {
        return userRepository.findAll().stream().map(userMapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public UserDTO assignRole(Long userId, RoleName roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado"));
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(Role.builder().name(roleName).build()));
        user.getRoles().add(role);
        return userMapper.toDTO(userRepository.save(user));
    }

    private UserDTO toDTO(User user) {
        return userMapper.toDTO(user);
    }
}

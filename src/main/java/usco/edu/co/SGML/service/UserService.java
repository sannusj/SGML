package usco.edu.co.SGML.service;

import usco.edu.co.SGML.model.dto.RegisterRequest;
import usco.edu.co.SGML.model.dto.UserDTO;
import usco.edu.co.SGML.model.enums.RoleName;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserDTO register(RegisterRequest request);
    Optional<UserDTO> findById(Long id);
    List<UserDTO> listAll();
    UserDTO assignRole(Long userId, RoleName roleName);
}

package usco.edu.co.SGML.model.dto;

import lombok.Data;
import java.util.Set;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private boolean enabled;
    private Set<String> roles; // nombres de rol como texto
}

package usco.edu.co.SGML.model.dto;

import lombok.Data;
import usco.edu.co.SGML.model.enums.RoleName;

@Data
public class RoleDTO {
    private Long id;
    private RoleName name;
}

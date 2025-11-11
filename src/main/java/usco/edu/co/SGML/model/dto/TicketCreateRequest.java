package usco.edu.co.SGML.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import usco.edu.co.SGML.model.enums.Prioridad;

@Data
public class TicketCreateRequest {
    @NotBlank
    @Size(max = 150)
    private String titulo;

    @NotBlank
    @Size(max = 1000)
    private String descripcion;

    @NotNull
    private Prioridad prioridad;

    // Activo es opcional; muchos tickets no refieren un activo específico
    private Long activoId;

    private Long asignadoId; // opcional

    // espacioId opcional: si es null se asignará el primer espacio disponible
    private Long espacioId;

    // Dependencia solicitante ligada al requerimiento
    @NotNull
    private Long dependenciaId;

    @NotNull
    private usco.edu.co.SGML.model.enums.CategoriaTicket categoria;
}

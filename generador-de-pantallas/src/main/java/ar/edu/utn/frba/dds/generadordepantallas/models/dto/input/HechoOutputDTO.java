package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class HechoOutputDTO {
    private Long id;
    private String titulo;
    private LocalDateTime fechaDelAcontecimiento;
}

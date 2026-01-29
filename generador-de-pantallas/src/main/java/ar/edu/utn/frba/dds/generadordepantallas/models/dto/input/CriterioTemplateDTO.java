package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;

import lombok.Data;

import java.util.List;

@Data
public class CriterioTemplateDTO {
    private Long id;
    private String nombre;
    private List<ValorCriterioDTO> camposRequeridos;
}

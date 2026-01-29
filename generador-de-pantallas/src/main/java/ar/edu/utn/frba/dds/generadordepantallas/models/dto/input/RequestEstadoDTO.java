package ar.edu.utn.frba.dds.generadordepantallas.models.dto.input;


import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class RequestEstadoDTO {
 private Long id; // un hecho o una solicitud
 private String estado;
 private Long idAdmin;
 private SugerenciasDTO sugerencias;
}

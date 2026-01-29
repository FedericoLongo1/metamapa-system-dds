package ar.edu.utn.frba.dds.estadisticas.models.dto.input;

import lombok.Data;

@Data
public class ConteoPorHorarioDTO {

    private Integer hora;
    private String campo;
    private Long cantidad;

    public ConteoPorHorarioDTO(Integer hora, Long cantidad, String campo) {
      this.campo = campo;
      this.hora = hora;
      this.cantidad = cantidad;
    }
  }

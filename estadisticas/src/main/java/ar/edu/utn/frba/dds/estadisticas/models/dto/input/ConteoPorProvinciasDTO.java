package ar.edu.utn.frba.dds.estadisticas.models.dto.input;

import lombok.Data;

 // @Builder
  @Data
public class ConteoPorProvinciasDTO {

    private String campo;
    private String provincia;
    private Long cantidad;


    public ConteoPorProvinciasDTO(String campo, String provincia, Long cantidad) {
      this.campo = campo;
      this.provincia = provincia;
      this.cantidad = cantidad;
    }

  }
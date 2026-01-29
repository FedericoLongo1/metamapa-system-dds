package ar.edu.utn.frba.dds.estadisticas.models.dto.output;

import lombok.Data;

@Data
public class HoraTopPorCategoriaDTO {
    private String categoria;
    private Integer horaDelDia;
    private Long cantidad;

    public HoraTopPorCategoriaDTO(String categoria, Integer horaDelDia, Long cantidad) {
        this.categoria = categoria;
        this.horaDelDia = horaDelDia;
        this.cantidad = cantidad;
    }
}

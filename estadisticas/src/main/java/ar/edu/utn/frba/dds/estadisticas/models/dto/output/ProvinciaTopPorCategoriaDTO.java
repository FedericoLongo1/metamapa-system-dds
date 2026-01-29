package ar.edu.utn.frba.dds.estadisticas.models.dto.output;

import lombok.Data;

@Data
public class ProvinciaTopPorCategoriaDTO {
    private String categoria;
    private String provincia;
    private Long cantidad;

    public ProvinciaTopPorCategoriaDTO(String categoria, String provincia, Long cantidad) {
        this.categoria = categoria;
        this.provincia = provincia;
        this.cantidad = cantidad;
    }
}

package ar.edu.utn.frba.dds.estadisticas.models.dto.output;

public class CategoriaTopDTO {
    private String categoria;
    private Long cantidad;

    public CategoriaTopDTO(String categoria, Long cantidad) {
        this.categoria = categoria;
        this.cantidad = cantidad;
    }

}
package ar.edu.utn.frba.dds.estadisticas.models.dto.output;

import lombok.Data;

@Data
public class ProvinciaTopDeColeccionDTO {
    private String coleccionHandle;
    private String provincia;
    private Long cantidad;

    public ProvinciaTopDeColeccionDTO(String coleccionHandle, String provincia, Long cantidad) {
        this.coleccionHandle = coleccionHandle;
        this.provincia = provincia;
        this.cantidad = cantidad;
    }
    }

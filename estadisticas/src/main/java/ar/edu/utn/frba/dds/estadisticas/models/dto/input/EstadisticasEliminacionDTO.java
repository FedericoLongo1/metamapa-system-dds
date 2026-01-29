package ar.edu.utn.frba.dds.estadisticas.models.dto.input;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class EstadisticasEliminacionDTO {
    private  Long solicitudId;
    private  Long estadoActualId;

    public EstadisticasEliminacionDTO(Long solicitudId, Long estadoActualId) {
        this.solicitudId = solicitudId;
        this.estadoActualId = estadoActualId;
    }
}

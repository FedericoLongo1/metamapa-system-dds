package ar.edu.utn.frba.dds.models.dto.output;

public class EstadisticasEliminacionDTO {
    private  Long solicitudId;
    private  Long estadoActualId;

    public EstadisticasEliminacionDTO(Long solicitudId, Long estadoActualId) {
        this.solicitudId = solicitudId;
        this.estadoActualId = estadoActualId;
    }
}

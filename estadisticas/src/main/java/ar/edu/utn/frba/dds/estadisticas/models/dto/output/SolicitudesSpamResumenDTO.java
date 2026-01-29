package ar.edu.utn.frba.dds.estadisticas.models.dto.output;

public class SolicitudesSpamResumenDTO {
    private Long totales;
    private Long spam;
    private Double porcentajeSpam;

    public SolicitudesSpamResumenDTO(Long totales, Long spam, Double porcentajeSpam) {
        this.totales = totales;
        this.spam = spam;
        this.porcentajeSpam = porcentajeSpam;
    }
}

package ar.edu.utn.frba.dds.fuenteproxyservice.models.entities;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.SolicitudEliminacionInputDTO;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
@Entity
@Table(name="solicitud-eliminacion")
public class SolicitudEliminacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "hecho")
    private Long idHecho;
    @Column(name = "fecha_hora_eliminacion")
    private LocalDateTime fechaHoraEliminacion;
    @Column(name = "fuente_externa")
    private String fuenteExterna;

    static public SolicitudEliminacion of(SolicitudEliminacionInputDTO solicitudDTO) {
        return SolicitudEliminacion.builder()
                .idHecho(solicitudDTO.getIdHecho())
                .fechaHoraEliminacion(LocalDateTime.now())
                .fuenteExterna(solicitudDTO.getFuenteExterna())
                .build();
    }
}

package ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name="solicitudDeModificacion")
public class SolicitudDeModificacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "id_hecho", referencedColumnName = "id")
    private Hecho hecho;

    @Column(name="fechaDeGeneracion")
    private LocalDateTime fechaDeGeneracion;

    @Enumerated(EnumType.STRING)
    private EstadoRevision estado;

    @Column(name="id_administrador")
    private Long idAdministrador;

    @OneToOne
    @JoinColumn(name = "id_cambiosDeHecho", referencedColumnName = "id")
    private HechoModificado cambios;

    @OneToOne
    @JoinColumn(name = "id_sugerenciaSolicitud", referencedColumnName = "id")
    private SugerenciaSolicitud sugerenciaSolicitud;

    public static SolicitudDeModificacion of(Hecho hecho, HechoModificado cambios) {
        return SolicitudDeModificacion
                .builder()
                .hecho(hecho)
                .fechaDeGeneracion(LocalDateTime.now())
                .estado(EstadoRevision.PENDIENTE)
                .cambios(cambios)
                .build();
    }

    public void cambiarEstado(EstadoRevision estado, Long admin_id) {
            this.setEstado(estado);
            this.setIdAdministrador(admin_id);
    }

}


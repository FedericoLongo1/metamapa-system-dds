package ar.edu.utn.frba.dds.models.entities.Solicitud;

import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder

@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "solicitud_de_eliminacion")
public class SolicitudDeEliminacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "id_estadoActual", referencedColumnName = "id")
    private EstadoSolicitud estadoActual;

    @OneToMany(mappedBy = "solicitudDeEliminacion", cascade = CascadeType.ALL)
    private List<EstadoSolicitud> historial;

   // @Column(name = "motivo")
   @Embedded
   private Motivo motivo;

   @ManyToOne
   @JoinColumn(name = "id_hecho", referencedColumnName = "id")
   private Hecho hecho;

    public static SolicitudDeEliminacion of(Hecho hecho, String contenido) {
        SolicitudDeEliminacion solicitud = SolicitudDeEliminacion
                .builder()
                .historial(new ArrayList<>())
                .motivo(new Motivo(contenido))
                .hecho(hecho)
                .build();

        // Crear estado inicial
        EstadoSolicitud estadoInicial = new EstadoSolicitud();
        estadoInicial.setSolicitudDeEliminacion(solicitud);
        solicitud.setEstadoActual(estadoInicial);
        solicitud.getHistorial().add(estadoInicial);

        return solicitud;
    }

    public void cambiarEstado(Estados_Posibles estado, Long Id_administrador) {
        // Si ya existe un estado actual, agregarlo al historial
        if (this.estadoActual != null) {
            this.historial.add(this.estadoActual);
        }

        // Crear el nuevo estado con la relación bidireccional establecida
        EstadoSolicitud nuevoEstado = new EstadoSolicitud(estado, Id_administrador);
        nuevoEstado.setSolicitudDeEliminacion(this);

        // Establecer como estado actual
        this.estadoActual = nuevoEstado;

        // Agregar también al historial para mantener consistencia
        this.historial.add(nuevoEstado);
    }

}


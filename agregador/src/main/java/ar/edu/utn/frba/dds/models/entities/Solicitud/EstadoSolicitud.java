package ar.edu.utn.frba.dds.models.entities.Solicitud;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor

@Entity
public class EstadoSolicitud {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "estado")
    private Estados_Posibles estado;

    @Column(name = "fechaDeModificacion")
    private LocalDateTime fecha;

    @Column(name = "modificadoPor")
    private Long modificadoPor;

    @ManyToOne
    @JoinColumn(name = "id_solicitud")
    private SolicitudDeEliminacion solicitudDeEliminacion;

    public EstadoSolicitud() {
        this.estado = Estados_Posibles.PENDIENTE;
        this.fecha = LocalDateTime.now();
        this.modificadoPor = null;
    }

    public EstadoSolicitud(Estados_Posibles estado, Long Id_administrador) {
        this.estado = estado;
        this.fecha = LocalDateTime.now();
        this.modificadoPor = Id_administrador;
    }

}

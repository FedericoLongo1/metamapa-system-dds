package ar.edu.utn.frba.dds.models.entities.Fuente;

import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.List;

@SuperBuilder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@Table(name="fuente")
@DiscriminatorColumn(name = "tipoFuente")
public abstract class Fuente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="url")
    private String url;

    @Column(name = "tipoFuente", insertable = false, updatable = false)
    private String tipoFuente;

    @OneToMany(mappedBy = "fuente")
    @JsonManagedReference
    private List<Hecho> hechos;

    public abstract List<Hecho> hechosDesdeFuente(WebClient client, String nombreArchivo);

    public abstract List<Hecho> buscarHechosActualizadosRecientemente(WebClient client);

    public abstract void actualizarVigenciaHecho(WebClient client, Long idHecho);

    public void actualizarHechos(List<Hecho> hechos){
     this.hechos.clear();
     this.hechos.addAll(hechos);
    }

}

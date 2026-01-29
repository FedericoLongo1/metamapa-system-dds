package ar.edu.utn.frba.dds.models.entities.Info;

import ar.edu.utn.frba.dds.models.entities.Info.criterios.Respuesta;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.ValorCriterio;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_criterio")
public abstract class Criterio {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String nombre;

  @OneToMany(fetch = FetchType.EAGER,cascade = CascadeType.ALL)
  @JoinColumn(name = "criterio_id")
  private List<ValorCriterio> camposRequeridos;

  public abstract boolean cumpleCriterio(Hecho hecho, List<Respuesta> respuestas);

  protected String buscarRespuesta(List<Respuesta> respuestas, String nombreCampo) {
    return respuestas.stream()
            .filter(r -> r.getValorCriterio().getNombre().equals(nombreCampo))
            .map(Respuesta::getRespuesta)
            .findFirst()
            .orElse(null);
  }
}
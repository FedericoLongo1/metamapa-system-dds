package ar.edu.utn.frba.dds.models.entities.TemplateConsenso;

import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.*;
import lombok.Getter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Getter

@Entity
@Table(name = "algoritmoConsenso")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Consenso {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(name = "tipo", insertable = false, updatable = false)
  private String tipo;
  //TODO cambiar para hacer una composición
  public List<Hecho> ejecutarAlgoritmo(List<Fuente> fuentesAsociadas, List<Hecho> hechosColeccion){

    Map<Hecho, Integer> aparicionesDeUnHecho = this.contarApariciones(hechosColeccion);

    Set<Hecho> hechosConsensuados = hechosConsensuados(aparicionesDeUnHecho, fuentesAsociadas.size());

    return hechosColeccion.stream()
        .filter(h -> hechosConsensuados.stream().anyMatch(h2 -> esElMismoHecho(h, h2)))
        .toList();
  }


  public Map<Hecho, Integer> contarApariciones(List<Hecho> hechos) {
    Map<Hecho, Integer> apariciones = new HashMap<>();

    for (Hecho nuevoHecho : hechos) {

      Hecho hechoExistente = apariciones.keySet().stream()
          .filter(h -> esElMismoHecho(h, nuevoHecho))
          .findFirst()
          .orElse(null);

      if (hechoExistente != null) {
        apariciones.put(hechoExistente, apariciones.get(hechoExistente) + 1);
      } else {
        apariciones.put(nuevoHecho, 1);
      }
    }
    System.out.println(">>> APARICIONES DE HECHOS (agrupados por equals):");
    apariciones.forEach((h, count) -> System.out.println(h.getTitulo() + " [" + count + "]"));
    return apariciones;
  }

  public abstract Set<Hecho> hechosConsensuados(Map<Hecho, Integer> aparicionesDeUnHecho, Integer cantidadDeFuentes);

  public Boolean esElMismoHecho(Hecho hecho1, Hecho hecho2) {
    return hecho1.getTitulo().equals(hecho2.getTitulo()) &&
            hecho1.getDescripcion().equals(hecho2.getDescripcion()) &&
            hecho1.getFechaDelAcontecimiento().equals(hecho2.getFechaDelAcontecimiento())&&
            hecho1.getCategoria().getNombre().equals(hecho2.getCategoria().getNombre()) &&
            hecho1.getLugarDelAcontecimiento().getLatitud().equals(hecho2.getLugarDelAcontecimiento().getLatitud()) &&
            hecho1.getLugarDelAcontecimiento().getLongitud().equals(hecho2.getLugarDelAcontecimiento().getLongitud());

  }

}

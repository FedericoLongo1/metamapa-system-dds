package ar.edu.utn.frba.dds.models.entities.TemplateConsenso;

import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@DiscriminatorValue(value = "mayoria simple")
public class MayoriaSimple extends Consenso{

  public Set<Hecho> hechosConsensuados(Map<Hecho, Integer> apariciones, Integer cantidadDeFuentes) {
    return apariciones.entrySet()
            .stream()
            .filter(e -> e.getValue() >= Math.floorDiv(cantidadDeFuentes, 2))
            .flatMap(e -> apariciones.keySet().stream()
                    .filter(h -> esElMismoHecho(h, e.getKey())))
            .collect(Collectors.toSet());
  }
}

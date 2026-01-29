package ar.edu.utn.frba.dds.models.entities.TemplateConsenso;

import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@DiscriminatorValue(value = "multiples menciones")
public class MultiplesMenciones extends Consenso{

  public Set<Hecho> hechosConsensuados(Map<Hecho, Integer> apariciones, Integer cantidadDeFuentes) {

    Map<Hecho, Integer> hechosRepetidos = apariciones.entrySet().stream()
        .filter(e -> e.getValue() > 1)
        .collect(Collectors
            .toMap(Map.Entry::getKey, Map.Entry::getValue));
    

    Map<String, Integer> conteoTitulos = new HashMap<>();
    for (Hecho h : apariciones.keySet()) {
      String titulo = h.getTitulo();
      conteoTitulos.put(titulo, conteoTitulos.getOrDefault(titulo, 0) + 1);
    }


    Set<Hecho> consensuados = new HashSet<>();
    for (Hecho h : hechosRepetidos.keySet()) {
      if (Objects.equals(conteoTitulos.get(h.getTitulo()), hechosRepetidos.get(h))) {
        consensuados.add(h);
      }
    }

    return consensuados;
  }



}

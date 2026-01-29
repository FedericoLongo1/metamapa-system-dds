package ar.edu.utn.frba.dds.models.entities.TemplateConsenso;

import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.util.Map;
import java.util.Set;

@Entity
@DiscriminatorValue(value = "default")
public class Default extends Consenso{

  public Set<Hecho> hechosConsensuados(Map<Hecho, Integer> apariciones, Integer cantidadDeFuentes){
    return apariciones.keySet();
  }

}

package ar.edu.utn.frba.dds.models.repositories.impl;

import lombok.Getter;
import org.springframework.stereotype.Repository;


@Getter
@Repository
public class CriterioRepository {
/*
  private final Set<Criterio> criterios;

  public CriterioRepository(){
    this.criterios = new HashSet<>();
    this.criterios.add(new ImplementacionCriterio());
  }

  @Override
  public Criterio criterioCorrespondiente(String nombre){
    List<Criterio> criterioCorrrespondiente = criterios.stream()
        .filter(criterio -> criterio.getNombre().equals(nombre))
        .toList();

    if (!criterioCorrrespondiente.isEmpty()){
      return criterioCorrrespondiente.get(0);
    } else {
      throw new NullPointerException("No se encontro un criterio correspondiente");
    }
  }
*/
}


package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.entities.Hecho;
import ar.edu.utn.frba.dds.models.entities.archivos.Archivo;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;

import java.util.*;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Repository;

@Repository
@Getter
@Setter

public class HechoRepository {
/*
  public HashMap<Integer, Hecho> hechos;
  private Integer idHecho = 1;

  public HechoRepository() {
    this.hechos = new HashMap<>();
  }

  @Override
  public HashMap<Integer, Hecho> getHechos() {
    return this.hechos;
  }

  //TODO:usar atomic long para el ID
  @Override
  public void save(Hecho hecho) {
    this.hechos.put( this.idHecho, hecho);
    this.idHecho++;
  }

  @Override
  public Hecho hechosPorID(Integer idH) {
    if (this.hechos.get(idH) == null){
      throw new NullPointerException("No existe hecho asignado al ID");
    }
    return (hechos.get(idH));
  }

  @Override
  public List<Hecho> obtenerHechos(){
    return this.hechos.values().stream().toList();
  }

  @Override
  public List<Map.Entry<Integer, Hecho>> obtenerHechosDeArchivo(Archivo archivo){
    return this.hechos.entrySet()
        .stream()
        .filter(entry -> entry.getValue().getArchivo().equals(archivo))
        .toList();
  };

  @Override
  public void limpiarHechosArchivo(String path, List<Hecho> hechos){

    Map<Integer, Hecho> filtrado = this.hechos.entrySet().stream()
            .filter(entry -> entry.getValue().getArchivo().getPath().equals(path))
            .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    Map.Entry::getValue
            ));

    List<Integer> clavesAReemplazar = filtrado.keySet().stream().toList();

    int i = 0;
    while (i < clavesAReemplazar.size() && i < hechos.size()){
      this.hechos.put(clavesAReemplazar.get(i), hechos.get(i));
      i++;
    }

    if (i < hechos.size()) {
      for (int j = i; j < hechos.size(); j++){
        save(hechos.get(j));
      }
    }

    if (i < clavesAReemplazar.size()){
      for (int j = i; j < clavesAReemplazar.size(); j++){
        this.hechos.remove(clavesAReemplazar.get(j));
      }
    }
  }

  @Override
  public Hecho obtenerHechoPorId(Integer idHecho){
    return this.hechos.get(idHecho);
  }

 */

}
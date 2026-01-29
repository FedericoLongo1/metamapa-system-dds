package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Repository
public class HechoRepository {

/*
  public HashMap<Integer, Hecho> hechos;
  private Long idHecho = 1L;

  public HechoRepository() {
    this.hechos = new HashMap<>();
  }


  public HashMap<Integer, Hecho> getHechos() {
    return this.hechos;
  }


  public void save(Hecho hecho) {
    this.hechos.put( this.idHecho, hecho);
    hecho.setId(idHecho); //Ver luego si sacar de la entidad de dominio
    this.idHecho++;
  }

  public Hecho hechosPorID(Integer idH) {
    if (this.hechos.get(idH) == null){
      throw new NullPointerException("No se encontró el hecho");
    }
    return (hechos.get(idH));
  }


  public List<Hecho> obtenerHechos(){
    return this.hechos.values().stream().toList();
  }


  public void actualizarHecho(Hecho hecho) {
    List<Hecho> hechosConMismoId = new ArrayList<>();
    try {
      hechosConMismoId.addAll(hechos.values().stream()
          .filter(h -> h.getFuente().getUrl().equals(hecho.getFuente().getUrl()) && h.getIdOrigen().equals(hecho.getIdOrigen()))
          .toList());
      if (hechosConMismoId.isEmpty()) {
        this.hechos.put(idHecho++, hecho);
      } else {
        Hecho existente = hechosConMismoId.get(0);
        existente.setTitulo(hecho.getTitulo());
        existente.setDescripcion(hecho.getDescripcion());
        existente.setCategoria(hecho.getCategoria());
        existente.setLugarDelAcontecimiento(hecho.getLugarDelAcontecimiento());
        existente.setFechaDelAcontecimiento(hecho.getFechaDelAcontecimiento());
        existente.setFechaDeModificacion(LocalDateTime.now());
        existente.cambiarVigencia(hecho.getVigente());
      }

    } catch (Exception e) {
      if (hechosConMismoId.isEmpty()) {
        this.hechos.put(idHecho++, hecho);
      }
    }
  }
  //TODO: si hecho.getIdOrigen() es null, se rompe por NullPointerException


  public void reiniciarHechos(){
    hechos = new HashMap<Integer, Hecho>();
  }
  */

}

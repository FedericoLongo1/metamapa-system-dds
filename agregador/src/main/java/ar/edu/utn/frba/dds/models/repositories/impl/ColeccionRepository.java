package ar.edu.utn.frba.dds.models.repositories.impl;

import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.repositories.IColeccionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;


@Repository
public class ColeccionRepository  {
  /*
  private Integer nextHandle = 1;
  private Set<Coleccion> colecciones;

  public void saveColeccion(Coleccion coleccion) {
    coleccion.setHandle(nextHandle.toString());
    this.colecciones.add(coleccion);
    nextHandle++;
  }

  public ColeccionRepository(){
    this.colecciones = new HashSet<>();
  }


  evaluarHechos(hechos){
  this.colecciones.stream().forEach(c -> c.getcriteriodePertenencia().stream()
   }


  @Override
  public Set<Coleccion> getColecciones() {
    return colecciones;
  }

  public Coleccion coleccionPorHandle(String handle){
    return colecciones.stream()
        .filter(coleccion-> coleccion.getHandle().equals(handle))
        .findFirst()
        .orElseThrow(()-> new ResponseStatusException(HttpStatus.BAD_REQUEST,"No se encontro la Coleccion con el handle:" + handle ));
  }

  @Override
  public List<Hecho> obtenerHechosDeUnaColeccion(String handle){
    if (colecciones.isEmpty()){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Aun no existen colecciones");
    }
    return colecciones.stream().filter( c -> Objects.equals(c.getHandle(), handle)).toList().get(0).getHechos();
  }
@Override
  public void actualizarColecciones(List<Hecho> hechos){
    this.colecciones.forEach(c -> c.actualizarHechos(hechos));
  }

  @Override
  public void eliminarColeccion(String handle){
    this.colecciones.removeIf(c -> c.getHandle().equals(handle));
  }
*/
}

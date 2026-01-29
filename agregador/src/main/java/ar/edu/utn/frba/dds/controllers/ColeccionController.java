package ar.edu.utn.frba.dds.controllers;


import ar.edu.utn.frba.dds.models.dto.input.*;
import ar.edu.utn.frba.dds.models.dto.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.models.dto.output.PaginaDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Consenso;
import ar.edu.utn.frba.dds.services.IColeccionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController()
public class ColeccionController {
  private final IColeccionService coleccionService;

  public ColeccionController(IColeccionService coleccionService){this.coleccionService = coleccionService;}

  @GetMapping("public/coleccion")
  public List<ColeccionOutputDTO>   leerColeccion(){
    return this.coleccionService.obtenerColecciones();
  }

  @GetMapping("public/coleccion/{handle}")
  public ColeccionOutputDTO leerColeccion(@PathVariable String handle){
    return this.coleccionService.obtenerColeccionPorHandle(handle);
  }

  @GetMapping("public/coleccion/paginados")
  public PaginaDTO<ColeccionOutputDTO> buscarColeccionesPaginadas(
          @RequestParam int page,
          @RequestParam int size) {
    return PaginaDTO.of(this.coleccionService.obtenerColeccionesPagina(page, size));
  }

  @GetMapping("public/coleccion/hecho")
  public List<HechoDTO> obtenerTodosLosHechos(@RequestParam String handle){
    try{
    return coleccionService.obtenerTodosLosHechosDeColeccion(handle);
  } catch(ResponseStatusException e){
      throw e;
    }
  }
  @PostMapping("/admin/coleccion")
  public ColeccionOutputDTO crearColeccion(@RequestBody ColeccionInputDTO coleccionInput){
    if (coleccionInput.getCriterios() == null){
      coleccionInput.setCriterios(List.of());
    }
    if (coleccionInput.getFuentes() == null){
      coleccionInput.setFuentes(List.of());
    }
    return this.coleccionService.crearColeccion(coleccionInput);
  }

  @PutMapping("/admin/coleccion")
  public ColeccionOutputDTO actualizarColeccion(@RequestBody ActualizarColeccionDTO peticion){

    // La petición ya trae el DTO correcto (ColeccionInputDTO)
    if (peticion.getNuevaColeccion().getFuentes() == null){
      peticion.getNuevaColeccion().setFuentes(List.of());
    }

    // 👇 CAMBIO: El campo ahora se llama 'criterios'
    if (peticion.getNuevaColeccion().getCriterios() == null){
      peticion.getNuevaColeccion().setCriterios(List.of());
    }

    // La llamada al servicio ahora es correcta
    return this.coleccionService.actualizarColeccion(peticion.getHandle(), peticion.getNuevaColeccion());
  }

  @DeleteMapping("/admin/coleccion")
  public void eliminarColeccion(@RequestParam String handle){
    this.coleccionService.eliminarColeccion(handle);
  }

  @PatchMapping("/admin/coleccion")
  public void gestionarFuentes(@RequestBody ManejarFuentesColeccionDTO dto){
    coleccionService.modificarFuenteDeColeccion(dto.getHandle(),dto.getFuenteId());
  }


  @PatchMapping("/admin/consenso")
  public void cambiarAlgoritmo(@RequestBody CambiarAlgoritmoConsensoDTO peticion) {
    try {
      coleccionService.cambiarAlgoritmoDeConsenso(peticion.getHandle(), peticion.getAlgoritmo());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  //por simplicidad coloco estos endpoint aca ya que esta relacionado con las colecciones
  @GetMapping("public/criterios")
  public List<Criterio> obtenerTodosLosCriterios(){
    return this.coleccionService.obtenerTodosLosCriterios();
  }
  @GetMapping("public/algoritmos")
  public List<Consenso> obtenerTodosLosAlgoritmos(){
    return this.coleccionService.obtenerTodosLosAlgoritmos();
  }

  @GetMapping("public/coleccionesSugeridas")
  public List<ColeccionOutputDTO> listar(
          @RequestParam(value = "q", required = false) String q,
          @RequestParam(value = "limit", required = false) Integer limit

  ) {
    System.out.println("======EN EL CONTROLLER DEL AGREGADOR====");
    System.out.println("String de búsqueda: " + q);
    return coleccionService.buscar(q, limit);
  }

  @GetMapping("public/imagenColeccion/{archivo}")
  public byte[] obtenerImagenColeccion(@PathVariable String archivo){
    return this.coleccionService.obtenerMultimedia(archivo);
  }

}

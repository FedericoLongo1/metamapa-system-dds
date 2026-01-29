package ar.edu.utn.frba.dds.controllers;

import ar.edu.utn.frba.dds.models.dto.input.*;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.services.IColeccionService;
import ar.edu.utn.frba.dds.services.IHechoService;
import ar.edu.utn.frba.dds.services.ISolicitudService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import org.springframework.http.ResponseEntity;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class HechosController {

    private final IColeccionService coleccionService;
    private final ISolicitudService solicitudService;
    private final IHechoService hechoService;

    public HechosController(IColeccionService coleccionService, ISolicitudService solicitudService, IHechoService hechoService) {
        this.coleccionService = coleccionService;
        this.solicitudService = solicitudService;
        this.hechoService = hechoService;
    }

  @PostMapping("/public/hechos")
  public List<HechoDTO> buscarHechosColeccion(@RequestBody HechosColeccionDTO dto) {
    if (!dto.getFiltros().getTitulo().isEmpty() || !dto.getFiltros().getCategoria().isEmpty() || !dto.getFiltros().getDescripcion().isEmpty() || !dto.getFiltros().getFechaDesde().isEmpty() || !dto.getFiltros().getFechaHasta().isEmpty()) {
      return this.coleccionService.devolverHechosDeUnaColeccionFiltrados(dto.getHandle(), dto.getCurado(), dto.getFiltros());
    }
      return this.coleccionService.devolverHechosDeUnaColeccion(dto.getHandle(), dto.getCurado());
  }

    @GetMapping("/public/hechos/{id}")
    public HechoDTO obtenerHechoPorId(@PathVariable Long id) {
        Hecho hecho = this.hechoService.obtenerHechoPorId(id);

        return HechoDTO.of(hecho);
    }

  @GetMapping("/admin/solicitud")
  public List<SolicitudDeEliminacionOutputDTO> obtenerSolicitudDeEliminacion(){
    return this.solicitudService.obtenerSolicitudes();
  }
  /*
  @GetMapping("/public/categorias")
  public List<CategoriaDTO> obtenerCategorias(){
        return this.hechoService.obtenerCategorias();
  }
   */

  @PostMapping("/public/solicitud")
  public void crearSolicitudDeEliminacion(@RequestBody SolicitudDeEliminacionInputDTO dto){
      this.solicitudService.solicitarEliminar(dto.getId_hecho(), dto.getContenido());
  }

  @PatchMapping("/admin/solicitud")
  public void gestionarSolicitudDeEliminacion(@RequestBody RequestManejarSolicitudDTO dto){
      this.solicitudService.manejarSolicitud(dto.getIdUsuario(),dto.getIdSolicitud(), dto.getEstado());
  }


    @PostMapping("/admin/etiquetas")
    public void agregarEtiqueta(@RequestBody NombreEtiquedaDTO etiqueta) {
        this.hechoService.registrarEtiqueta(etiqueta.getNombre());
    }


    @GetMapping("/admin/solicitudEliminacion/{id}")
    public SolicitudDeEliminacionOutputDTO obtenerSolicitudDeEliminacionPorId(@PathVariable Long id){

      return this.solicitudService.obtenerSolicitudDeEliminacionPorId(id);
    }

    @PostMapping("/admin/solicitudEliminacion/{id}/rechazar")
    public ResponseEntity<Void> rechazar(@PathVariable Long id,
                                         @RequestBody Long idAdministrador) {
        this.solicitudService.rechazarSolicitud(idAdministrador, id) ;
        return ResponseEntity.ok().build();
    }

  @PostMapping(
      value = "/public/redirigirModificacion",
      consumes = MediaType.MULTIPART_FORM_DATA_VALUE
  )
  public ResponseEntity<Void> redirigirSolicitudDeModificacion(
      @RequestPart("datos") RequestModificacionDTO modificaciones,
      @RequestPart(value = "multimedia", required = false) List<MultipartFile> archivos
  ) {
    System.out.println("Modificaciones a redirigir en el controller del agregador: " + modificaciones);
    System.out.println("Archivos recibidos del generador: " + (archivos != null ? archivos.size() : 0));

    this.solicitudService.redirigirModificacion(modificaciones, archivos);

    return ResponseEntity.ok().build();
  }

  @GetMapping(
      value = "/public/redirigirMultimedia/{idHecho}/{nombreArchivo}",
      produces = MediaType.ALL_VALUE
  )
  public ResponseEntity<byte[]> redirigirMultimediaHecho(
      @PathVariable Long idHecho,
      @PathVariable String nombreArchivo
  ) {
    return this.hechoService.redirigirMultimediaHecho(idHecho, nombreArchivo);
  }


}

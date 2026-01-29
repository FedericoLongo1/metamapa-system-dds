package ar.edu.utn.frba.dds.fuentedinamicaservice.controllers;


import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.RequestEstadoDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.PaginaDTO;

import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.Console;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import ar.edu.utn.frba.dds.fuentedinamicaservice.service.IHechosService;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.HechoOutputDTO;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/")
public class HechosController {

  private final IHechosService hechosService;

  public HechosController(IHechosService hechosService) {
    this.hechosService = hechosService;
  }

  @GetMapping("/hechos")
  public List<HechoOutputDTO> buscarTodos(@RequestParam(required = false) Long id_contribuyente) {
    if (id_contribuyente != null) {
      return this.hechosService.devolverHechosDeUsuario(id_contribuyente);
    } else {
      return this.hechosService.devolverHechos();
    }
  }

  @GetMapping("/hechos/id/{id}")
  public HechoOutputDTO obtenerHechoPorId(@PathVariable Long id) {
    return this.hechosService.obtenerHechoPorId(id);
  }

  @GetMapping("/hechos/paginados")
  public PaginaDTO<HechoOutputDTO> buscarHechosPaginados(
          @RequestParam Long id_contribuyente,
          @RequestParam int page,
          @RequestParam int size) {
    return PaginaDTO.of(this.hechosService.devolverHechosPaginaDeUsuario(id_contribuyente, page, size));
  }


  @GetMapping("/hechos/hechosActualizados")
  public List<HechoOutputDTO> buscarHechosActualizados(@RequestParam(required = false) Integer id_contribuyente) {

      return this.hechosService.obtenerHechosActualizados();

  }

  @PostMapping(value="/hechos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public HechoOutputDTO subirHecho(
          @RequestParam(value = "multimedia", required = false) List<MultipartFile> multimedia,
          @RequestParam("titulo") String titulo,
          @RequestParam("descripcion") String descripcion,
          @RequestParam("categoria") String categoria,
          @RequestParam("latitud") Double latitud,
          @RequestParam("longitud") Double longitud,
          @RequestParam("fechaDelAcontecimiento") String fechaDelAcontecimiento,
          @RequestParam("id_usuario") Long idUsuario,
          @RequestParam("etiquetas") List<String> etiquetas
                         ) {

    if (multimedia != null) {
      multimedia = multimedia.stream()
              .filter(f -> f != null && !f.isEmpty())
              .toList();
    } else {
      multimedia = List.of();
    }

    try {
      HechoInputDTO hechoDTO = new HechoInputDTO();
      hechoDTO.setTitulo(titulo);
      hechoDTO.setDescripcion(descripcion);
      hechoDTO.setCategoria(categoria);
      hechoDTO.setLatitud(latitud);
      hechoDTO.setLongitud(longitud);
      hechoDTO.setFechaDelAcontecimiento(fechaDelAcontecimiento);
      hechoDTO.setId_usuario(idUsuario);
      hechoDTO.setEtiquetas(new HashSet<>(etiquetas));
      hechoDTO.setMultimedia(multimedia);
      return this.hechosService.subirHecho(hechoDTO);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @PatchMapping("/hechos")
  public void eliminarHecho(@RequestParam String id){
    this.hechosService.actualizarVigenciaHecho(Long.parseLong(id));
  }

  @GetMapping("/hechosPendientes")
  public List<HechoOutputDTO> buscarHechosPendientes() {
      return this.hechosService.devolverHechosARevisar();
  }

  @PostMapping("/hechosPendientes")
  public void actualizarEstadoHecho(@RequestBody RequestEstadoDTO req) {
    System.out.println("===========================REVISION LLEGA AL CONTROLLER DE DINÁMICA===========================");
    System.out.println("Request de estado: " + req);
    if (req.getSugerencias() == null) {
      this.hechosService.actualizarEstadoHecho(req.getId(), req.getEstado(), req.getIdAdmin());
    } else {
      this.hechosService.aceptarHechoConSugerencias(req.getId(), "aceptado_con_sugerencia", req.getIdAdmin(), req.getSugerencias());
    }
  }
  @GetMapping("/categorias")
  public List<Categoria> obtenerCategorias(){
    return this.hechosService.obtenerCategorias();
  }

  @GetMapping ("/hechos/multimedia/{archivo}")
  public byte[] obtenerMultimedia(@PathVariable String archivo){

    return this.hechosService.obtenerMultimedia(archivo);

  }
}

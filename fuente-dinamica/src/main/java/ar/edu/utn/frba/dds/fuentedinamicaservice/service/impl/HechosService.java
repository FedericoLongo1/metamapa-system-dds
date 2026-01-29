package ar.edu.utn.frba.dds.fuentedinamicaservice.service.impl;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.HechoInputDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.HechoOutputDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Etiqueta;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.EstadoRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.SugerenciaRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Lugar.Ubicacion;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.MultimediaHecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.ISugerenciaRevisionRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.IUbicacionRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.*;
import ar.edu.utn.frba.dds.fuentedinamicaservice.service.IHechosService;
import java.io.File;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HechosService implements IHechosService {
  private final IHechoRepository hechosRepository;
  private final ICategoriaRepository categoriaRepository;
  private final IUbicacionRepository ubicacionRepository;
  private final ISugerenciaRevisionRepository sugerenciaRepository;
  private final IEtiquetaRepository etiquetaRepository;
  private final Integer horasDesdeActualizacion;
  private final Path basePath = Paths.get("fuente-dinamica/src/main/java/ar/edu/utn/frba/dds/fuentedinamicaservice/models/MultimediaCargado");

  public HechosService(IHechoRepository hechoRepository, ICategoriaRepository categoriaRepository, IUbicacionRepository ubicacionRepository, ISugerenciaRevisionRepository sugerenciaRepository, IEtiquetaRepository etiquetaRepository, @Value("${time.since.update}") String horas) {
    this.hechosRepository = hechoRepository;
    this.categoriaRepository = categoriaRepository;
    this.ubicacionRepository = ubicacionRepository;
    this.sugerenciaRepository = sugerenciaRepository;
    this.etiquetaRepository = etiquetaRepository;

    this.horasDesdeActualizacion = Integer.parseInt(horas);
  }

  @Override
  public List<HechoOutputDTO> devolverHechos(){
    return this.hechosRepository.findAll()
        .stream()
        .filter(Hecho::getVigente)
        .map(HechoOutputDTO::of)
        .toList();
  }

  @Override
  public HechoOutputDTO obtenerHechoPorId(Long id) {
    return HechoOutputDTO.of(this.hechosRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Hecho no encontrado")));
  }

  @Override
  public Page<HechoOutputDTO> devolverHechosPaginaDeUsuario(Long idContribuyente, int page, int size) {
    Pageable pageable = PageRequest.of(page, size);

    Page<Hecho> hechosPage = this.hechosRepository.findByIdContribuyenteAndVigenteTrue(idContribuyente, pageable);

    return hechosPage.map(HechoOutputDTO::of);
  }

  @Override
  public List<HechoOutputDTO> devolverHechosDeUsuario(Long id_contribuyente){
    return this.hechosRepository
        .findAll()
        .stream()
        .filter(h -> h.getVigente() && h.getIdContribuyente().equals(id_contribuyente))
        .map(HechoOutputDTO::of)
        .toList();
  }

  @Override
  public List<HechoOutputDTO> devolverHechosARevisar(){
    return this.hechosRepository.findAll()
        .stream()
        .filter(h -> h.getVigente() && h.getEstadoRevision().equals(EstadoRevision.PENDIENTE))
        .map(HechoOutputDTO::of)
        .toList();
  }

  @Override
  public HechoOutputDTO subirHecho(HechoInputDTO hechoASubir){
    try {
      Categoria categoria = this.categoriaRepository
          .findFirstByNombre(hechoASubir.getCategoria())
          .orElseGet(() -> {
            Categoria nuevaCategoria = new Categoria();
            nuevaCategoria.setNombre(hechoASubir.getCategoria());
            return this.categoriaRepository.save(nuevaCategoria);
          });
      Hecho hecho = new Hecho();
      hecho.setTitulo(hechoASubir.getTitulo());
      hecho.setDescripcion(hechoASubir.getDescripcion());
      //this.categoriaRepository.catalogarHecho(hecho, hechoASubir.getCategoria());
      hecho.setCategoria(categoria);
      hecho.setIdContribuyente(hechoASubir.getId_usuario());
      hecho.setFechaDeCarga(LocalDateTime.now());
      hecho.setFechaDelAcontecimiento(LocalDateTime.parse(hechoASubir.getFechaDelAcontecimiento()));
      hecho.setFechaDeModificacion(LocalDateTime.now());
      Set<Etiqueta> etiquetas = hechoASubir.getEtiquetas().stream()
          .map(nombre -> etiquetaRepository.findByNombreEtiqueta(nombre)
              .orElseGet(() -> etiquetaRepository.save(new Etiqueta(nombre))))
          .collect(Collectors.toSet());
      hecho.setEtiquetas(etiquetas);

      List<String> rutasGuardadas = guardarArchivos(hechoASubir.getMultimedia());

      List<MultimediaHecho> multimedia = rutasGuardadas.stream().map(MultimediaHecho::new).toList();
      hecho.agregarMultimedia(multimedia);
      hecho.setVigente(Boolean.TRUE);
      hecho.setEstadoRevision(EstadoRevision.PENDIENTE);
      Ubicacion ubicacion = new Ubicacion(hechoASubir.getLatitud(), hechoASubir.getLongitud());
      this.ubicacionRepository.save(ubicacion);
      hecho.setLugarDelAcontecimiento(ubicacion);

      this.hechosRepository.save(hecho);

      return HechoOutputDTO.of(hecho);
    } catch (Exception e) {
      System.out.println(e.getMessage());
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Error al subir hecho: " + e.getMessage(), e);
    }

  }

  private List<String> guardarArchivos(List<MultipartFile> archivos) throws IOException {
    List<String> paths = new ArrayList<>();

    // crea la carpeta si no existe
    if (Files.notExists(basePath)) {
      Files.createDirectories(basePath);
    }

    for (MultipartFile archivo : archivos) {

      String contentType = archivo.getContentType();
      if (contentType == null ||
              !(contentType.startsWith("image/") || contentType.startsWith("video/"))) {
        throw new IllegalArgumentException(
                "Extensión de archivo no permitida: " + archivo.getOriginalFilename());
      }

      String nombre = Instant.now().toEpochMilli() + "_" + archivo.getOriginalFilename();
      Path destino = basePath.resolve(nombre);

      Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

      paths.add(nombre);
    }
    return paths;
  }


  @Override
  public List<HechoOutputDTO> obtenerHechosActualizados(){
    return this.hechosRepository.findAll()
        .stream()
        .filter(hecho-> Duration.between(hecho.getFechaDeModificacion(), LocalDateTime.now())
            .toHours()<horasDesdeActualizacion).map(HechoOutputDTO::of)
        .toList();
  }



  @Override
  public void actualizarEstadoHecho(Long idHecho, String estado, Long idAdmin){
    //TODO: verificar que el usuario que realiza la peiticion sea un administrador
    Hecho hechoViejo = this.hechosRepository.findById(idHecho).get();

    if(!hechoViejo.getEstadoRevision().equals(EstadoRevision.PENDIENTE) && hechoViejo.getVigente()){
      return;
    }
    switch (estado.toLowerCase()){
      case "aceptado":
        hechoViejo.setEstadoRevision(EstadoRevision.ACEPTADO);
        break;
      case "rechazado":
        hechoViejo.setEstadoRevision(EstadoRevision.RECHAZADO);
        hechoViejo.setVigente(false);
        break;
    };
    this.hechosRepository.save(hechoViejo);
  }

  @Override
  public void aceptarHechoConSugerencias(Long idHecho, String estado, Long idAdmin, SugerenciasDTO sugerencias){
    Hecho hechoViejo = this.hechosRepository.findById(idHecho).get();

    if(!hechoViejo.getEstadoRevision().equals(EstadoRevision.PENDIENTE) && hechoViejo.getVigente()){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El hecho ya no se encuentra pendiente de revision");
    }

    if (estado.equalsIgnoreCase("aceptado_con_sugerencia")){
      hechoViejo.setEstadoRevision(EstadoRevision.ACEPTADO_CON_SUGERENCIA);
      SugerenciaRevision sugerenciaRevision = SugerenciaRevision.of(sugerencias);
      this.sugerenciaRepository.save(sugerenciaRevision);
      hechoViejo.setSugerencias(sugerenciaRevision);
      this.hechosRepository.save(hechoViejo);
    }
  }

  @Override
  public void actualizarVigenciaHecho(Long idHecho){
    Hecho unHecho = this.hechosRepository.findById(idHecho).get();
    unHecho.setVigente(false);
    this.hechosRepository.save(unHecho);
  }

  @Override
  public List<Categoria> obtenerCategorias() {
    return this.categoriaRepository
            .findAll()
            .stream()
            .toList();
  }

  @Override
  public byte[] obtenerMultimedia(String nombreArchivo) {
    try {

      String rutaArchivo = basePath.resolve(nombreArchivo).toFile().getAbsolutePath();

      File file = new File(rutaArchivo);

        if (!file.exists()) {
          System.out.println("Archivo no encontrado en ruta: " + rutaArchivo);
          throw new Exception("El archivo no se pudo encontrar");
        }

        // Leer bytes del archivo
        byte[] contenido = Files.readAllBytes(file.toPath());

      return contenido;

    } catch (Exception e) {
      e.printStackTrace();
      throw new RuntimeException("Error obteniendo multimedia del hecho", e);
    }
  }


}

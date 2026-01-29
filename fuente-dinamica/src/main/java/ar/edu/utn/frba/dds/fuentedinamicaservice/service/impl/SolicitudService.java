package ar.edu.utn.frba.dds.fuentedinamicaservice.service.impl;


import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SolicitudDeModificacionDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.SugerenciasDTO;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.MultimediaHecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.*;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.*;

import ar.edu.utn.frba.dds.fuentedinamicaservice.service.ISolicitudService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class SolicitudService implements ISolicitudService {
  private final IHechoRepository hechosRepository;
  private final ISolicitudDeModificacionRepository solicitudRepository;
  private final ISugerenciaSolicitudRepository sugerenciaRepository;

  private final ICategoriaRepository categoriaRepository;
  private final ICambiosRepository cambiosRepository;
  private final Integer limiteDias;
  private final Path basePath = Paths.get("fuente-dinamica/src/main/java/ar/edu/utn/frba/dds/fuentedinamicaservice/models/MultimediaCargado");

  public SolicitudService(IHechoRepository hechoRepository, ISolicitudDeModificacionRepository solicitudRepository, ICategoriaRepository categoriaRepository, ICambiosRepository cambiosRepository, ISugerenciaSolicitudRepository sugerenciaRepository, @Value("${limite.dias}") Integer limiteDias) {
    this.hechosRepository = hechoRepository;
    this.solicitudRepository = solicitudRepository;
    this.sugerenciaRepository = sugerenciaRepository;
    this.cambiosRepository = cambiosRepository;

    this.categoriaRepository = categoriaRepository;


    this.limiteDias = limiteDias;
  }

  @Override
  public void modificarHecho(Hecho hechoViejo, HechoModificado modificacionesDTO, SolicitudDeModificacion solicitud , EstadoRevision nuevoEstado, SugerenciaSolicitud sugerencias){

    if (!hechoViejo.puedeSerModificado(limiteDias)) {
      throw new IllegalArgumentException("No es posible modificar el Hecho");
    }

    // Para no permitir esto: "" como titulo o descripcion se puede hacer
    if (modificacionesDTO.getTitulo() != null && !modificacionesDTO.getTitulo().isBlank()) {
        hechoViejo.setTitulo(modificacionesDTO.getTitulo());
    }

    if (modificacionesDTO.getTitulo() != null) {
      hechoViejo.setTitulo(modificacionesDTO.getTitulo());
    }

    if (modificacionesDTO.getDescripcion() != null) {
      hechoViejo.setDescripcion(modificacionesDTO.getDescripcion());
    }

    if (modificacionesDTO.getCategoria() != null) {

      Categoria categoria = this.categoriaRepository
          .findFirstByNombre(modificacionesDTO.getCategoria())
          .orElseGet(() -> {
            Categoria nuevaCategoria = new Categoria();
            nuevaCategoria.setNombre(modificacionesDTO.getCategoria());
            return this.categoriaRepository.save(nuevaCategoria);
          });

      hechoViejo.setCategoria(categoria);
    }

    if (modificacionesDTO.getFechaDelAcontecimiento() != null) {
      hechoViejo.setFechaDelAcontecimiento(LocalDateTime.parse(modificacionesDTO.getFechaDelAcontecimiento()));
    }

    if (modificacionesDTO.getContenidoMultimedia() != null) {

      //Borro el multimedia viejo del hecho y ahora dejo el nuevo
      List <String> multimediaViejo = hechoViejo.getContenidoMultimedia().stream().map(MultimediaHecho::getPath).toList();
      hechoViejo.reinciarMultimedia();
      this.eliminarArchivos(multimediaViejo);

      hechoViejo.agregarMultimedia(modificacionesDTO.getContenidoMultimedia().stream().map(m -> new MultimediaHecho(m.getPath())).toList());
    }

    if (modificacionesDTO.getLatitud() != null) {
      hechoViejo.getLugarDelAcontecimiento().setLatitud(modificacionesDTO.getLatitud());
    }

    if (modificacionesDTO.getLongitud() != null) {
      hechoViejo.getLugarDelAcontecimiento().setLongitud(modificacionesDTO.getLongitud());
    }

    if (sugerencias != null){
      this.sugerenciaRepository.save(sugerencias);
      solicitud.setSugerenciaSolicitud(sugerencias);
    }

    hechoViejo.setEstadoRevision(nuevoEstado);
    hechoViejo.setFechaDeModificacion(LocalDateTime.now());
    this.hechosRepository.save(hechoViejo);
  }

  @Override
  public void eliminarArchivos(List<String> paths) {
    if (paths == null || paths.isEmpty()) {
      return;
    }

    for (String pathStr : paths) {
      try {
        Path archivo = Paths.get(pathStr);

        // Verificar que el archivo está dentro de la carpeta permitida (seguridad)
        if (!archivo.startsWith(basePath)) {
          System.err.println("Intento de eliminar archivo fuera del directorio permitido: " + pathStr);
          continue;
        }

        // Verificar que existe
        if (Files.exists(archivo)) {
          // Verificar que es un archivo regular (no directorio)
          if (Files.isRegularFile(archivo)) {
            Files.delete(archivo);
            System.out.println("✓ Archivo eliminado: " + pathStr);
          } else {
            System.err.println("No es un archivo regular: " + pathStr);
          }
        } else {
          System.out.println("⚠ Archivo no existe: " + pathStr);
        }

      } catch (IOException e) {
        System.err.println("✗ Error al eliminar: " + pathStr);
        e.printStackTrace();
      } catch (InvalidPathException e) {
        System.err.println("✗ Path inválido: " + pathStr);
        e.printStackTrace();
      }
    }
  }

  @Override
  public  List<String> guardarArchivos(List<MultipartFile> archivos) throws IOException {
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
  public void actualizarEstadoRevisionSolicitud(Long idSolicitud, String estado, Long idAdmin){
    //TODO: verificar que el usuario que realiza la peiticion sea un administrador
    SolicitudDeModificacion solicitud = this.solicitudRepository.findById(idSolicitud).get();
    Hecho hecho = solicitud.getHecho();

    if(!solicitud.getEstado().equals(EstadoRevision.PENDIENTE) && hecho.getVigente()){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud ya no se encuentra pendiente");
    }
    switch (estado.toLowerCase()){
      case "aceptado":
        solicitud.cambiarEstado(EstadoRevision.ACEPTADO, idAdmin);
        this.modificarHecho(solicitud.getHecho(), solicitud.getCambios(), solicitud, EstadoRevision.ACEPTADO, null);
        break;
      case "rechazado":
        solicitud.cambiarEstado(EstadoRevision.RECHAZADO, idAdmin);
        break;
    };
    this.solicitudRepository.save(solicitud);
  }

  @Override
  public void aceptarSolicitudConSugerencias(Long idSolicitud, String estado, Long idAdmin, SugerenciasDTO sugerencias){
    //TODO: verificar que el usuario que realiza la peiticion sea un administrador

    SolicitudDeModificacion solicitud = this.solicitudRepository.findById(idSolicitud).get();
    Hecho hecho = solicitud.getHecho();

    if(!solicitud.getEstado().equals(EstadoRevision.PENDIENTE) && hecho.getVigente()){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La solicitud ya no se encuentra pendiente");
    }

   if (estado.equalsIgnoreCase("aceptado_con_sugerencia")){
      solicitud.cambiarEstado(EstadoRevision.ACEPTADO_CON_SUGERENCIA, idAdmin);
      SugerenciaSolicitud sugerenciaSolicitud = SugerenciaSolicitud.of(sugerencias);
      this.sugerenciaRepository.save(sugerenciaSolicitud);
      solicitud.setSugerenciaSolicitud(sugerenciaSolicitud);

     //COn mati dijimos de que modifique el hecho solo cuando acepta
      // this.modificarHecho(solicitud.getHecho(), solicitud.getCambios(), solicitud, EstadoRevision.ACEPTADO_CON_SUGERENCIA, SugerenciaSolicitud.of(sugerencias));
    }
    this.solicitudRepository.save(solicitud);

  }

  @Override
  public List<SolicitudDeModificacionDTO> obtenerSolicitudes(){
   return this.solicitudRepository.findAll()
       .stream()
       .map(SolicitudDeModificacionDTO::of)
       .toList();
  }

  @Override
  public List<SolicitudDeModificacionDTO> obtenerSolicitudesPendientes(){
    return this.obtenerSolicitudes()
        .stream()
        .filter(s -> s.getEstado().equals("PENDIENTE"))
        .toList();
  }

  @Override
  public void almacenarSolicitudDeModificacion(Long id_hecho,
                                               HechoModificado cambios,
                                               List<MultipartFile> imagenes) throws IOException {

    // 1) Buscar el hecho de forma segura
    Hecho hecho = hechosRepository.findById(id_hecho)
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Hecho no encontrado con id " + id_hecho
        ));

    // 2) Validar si el hecho se puede editar (es más legible en positivo)
    boolean editable =
        hecho.getEstadoRevision() == EstadoRevision.PENDIENTE
            || hecho.getVigente()
            || hecho.getEstadoRevision() == EstadoRevision.ACEPTADO_CON_SUGERENCIA;

    if (!editable) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "El hecho no está disponible para ser editado"
      );
    }

    // 3) Guardar archivos solo si hay
    List<String> archivos = List.of();
    if (imagenes != null && !imagenes.isEmpty()) {
      archivos = this.guardarArchivos(imagenes);
    }

    List<MultimediaSolicitud> multimedia = archivos.stream().map(MultimediaSolicitud::new).toList();
    cambios.setContenidoMultimedia(multimedia);

    // 4) Persistir cambios + solicitud
    this.cambiosRepository.save(cambios);
    SolicitudDeModificacion unaSolicitud = SolicitudDeModificacion.of(hecho, cambios);
    this.solicitudRepository.save(unaSolicitud);
  }

  @Override
  public SolicitudDeModificacionDTO obtenerSolicitudDeModificacionPorId(Long id){
  SolicitudDeModificacion solicitud = this.solicitudRepository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud de modificación no encontrada"));
  return SolicitudDeModificacionDTO.of(solicitud);
  }

  @Override
  public byte[] obtenerImagenCambiosHecho(String nombreArchivo) {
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

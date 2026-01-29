package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dto.input.ColeccionInputDTO;
import ar.edu.utn.frba.dds.models.dto.input.CriterioConfigInputDTO;
import ar.edu.utn.frba.dds.models.dto.input.FiltroDTO;
import ar.edu.utn.frba.dds.models.dto.input.RespuestaInputDTO;
import ar.edu.utn.frba.dds.models.dto.output.ColeccionOutputDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Fuente.TipoFuente;
import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.CriterioColeccion;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.Respuesta;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.ValorCriterio;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Absoluta;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Consenso;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Default;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.MayoriaSimple;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.MultiplesMenciones;
import ar.edu.utn.frba.dds.models.repositories.*;
import ar.edu.utn.frba.dds.services.IColeccionService;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutionException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import jakarta.transaction.Transactional;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Service
@Setter
@Getter
public class ColeccionService implements IColeccionService {
  private IColeccionRepository coleccionRepository;
  private IHechoRepository hechosRepository;
  private IFuenteRepository fuenteRepository;
  private ICriterioRepository criterioRepository;
  private IConsensoRepository consensoRepository;
  private ICategoriaRepository categoriaRepository;
  private WebClient webClient;
  private IValorCriterioRepository valorCriterioRepository;
  private final Path basePath = Paths.get("agregador/src/main/java/ar/edu/utn/frba/dds/models/multimediaCargado");

  public ColeccionService(IColeccionRepository coleccionRepository, IHechoRepository hechosRepository, IFuenteRepository fuenteRepository, ICriterioRepository criterioRepository, IConsensoRepository consensoRepository,IValorCriterioRepository valorCriterioRepository, ICategoriaRepository categoriaRepository){
    ExchangeStrategies strategies = ExchangeStrategies.builder()
        .codecs(configurer ->
            configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) // 10 MB
        )
        .build();

    this.webClient = WebClient.builder()
        .exchangeStrategies(strategies)
        .build();

    this.coleccionRepository = coleccionRepository;
    this.hechosRepository = hechosRepository;
    this.fuenteRepository = fuenteRepository;
    this.criterioRepository = criterioRepository;
    this.consensoRepository = consensoRepository;
    this.valorCriterioRepository = valorCriterioRepository;
    this.categoriaRepository = categoriaRepository;
  }

  // 1. La firma del método cambia para aceptar el DTO
  public ColeccionOutputDTO crearColeccion(ColeccionInputDTO coleccionInput){

    List<CriterioColeccion> criteriosDePertenencia = new ArrayList<>();
    for (CriterioConfigInputDTO criterioInput : coleccionInput.getCriterios()) {

      // A. Buscar la plantilla de Criterio
      Criterio criterioTemplate = criterioRepository.findById(criterioInput.getCriterioTemplateId())
              .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El criterio " + criterioInput.getCriterioTemplateId() + " no existe."));

      List<Respuesta> respuestas = new ArrayList<>();
      if (criterioInput.getRespuestas() != null) {
        for (RespuestaInputDTO respuestaInput : criterioInput.getRespuestas()) {

          ValorCriterio valorCriterio = valorCriterioRepository.findById(respuestaInput.getValorCriterioId())
                  .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo " + respuestaInput.getValorCriterioId() + " no existe."));

          Respuesta respuesta = new Respuesta();
          respuesta.setValorCriterio(valorCriterio);
          respuesta.setRespuesta(respuestaInput.getValor());
          respuestas.add(respuesta);
        }
      }

      // C. Crear el CriterioColeccion (la "instancia" con las respuestas)
      CriterioColeccion criterioColeccion = new CriterioColeccion();
      criterioColeccion.setCriterio(criterioTemplate); // Asigna la plantilla
      criterioColeccion.setRespuestas(respuestas);     // Asigna las respuestas

      criteriosDePertenencia.add(criterioColeccion);
    }
    // --- Fin de la transformación ---

    if (coleccionInput.getTitulo() == null || coleccionInput.getDescripcion() == null){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    // 3. Crear la Coleccion (asumo que Coleccion.of acepta List<CriterioColeccion>)
    Coleccion coleccion = Coleccion.of(coleccionInput.getTitulo(), coleccionInput.getDescripcion(), criteriosDePertenencia);

    // 4. El resto de tu lógica (Fuentes, Consenso)
    List<Fuente> fuentesEncontrados = this.fuenteRepository.findByIdIn(coleccionInput.getFuentes());

    if(fuentesEncontrados.isEmpty() && !coleccionInput.getFuentes().isEmpty()){ // <-- Añadí un check
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encuentran registradas esas fuentes");
    }

    String nombreAlgoritmo = coleccionInput.getNombreAlgoritmo();
    if (nombreAlgoritmo == null || nombreAlgoritmo.isEmpty()){ // <-- Chequeo de null
      Optional<Consenso> consensoDefault = consensoRepository.findByTipo("default");
      coleccion.setConsenso(consensoDefault.get());
    } else {
      Optional<Consenso> consenso = consensoRepository.findByTipo(nombreAlgoritmo.toLowerCase());
      if (consenso.isEmpty()){
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe en el sistema ese algoritmo de consenso");
      }
      coleccion.setConsenso(consenso.get());
    }

    coleccion.cambiarFuentes(fuentesEncontrados);

    try {
      this.refrescarImagenColeccion(coleccion);}
    catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    coleccionRepository.save(coleccion); // Esto guardará todo en cascada
    return ColeccionOutputDTO.of(coleccion);
  }

  @Override
  public ColeccionOutputDTO obtenerColeccionPorHandle (String handle){
      return ColeccionOutputDTO.of(this.coleccionRepository.findById(handle).orElseThrow(
              () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
      ));
  }

  @Override
  public List<ColeccionOutputDTO> obtenerColecciones(){
   return this.coleccionRepository
       .findAll()
       .stream()
       .map(ColeccionOutputDTO::of)
       .toList();
  }

  // 👇 CAMBIO 1: La firma del método ahora acepta el DTO correcto
  @Override
  public ColeccionOutputDTO actualizarColeccion(String handle, ColeccionInputDTO coleccionModificada){

    // 1. Buscar la colección existente
    Coleccion coleccionVieja = coleccionRepository.findById(handle)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La colección no existe"));

    // 2. Buscar las fuentes
    List<Fuente> fuentesEncontrados = this.fuenteRepository.findByIdIn(coleccionModificada.getFuentes());


    if (fuentesEncontrados.size() != coleccionModificada.getFuentes().size()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Una o más fuentes no se encuentran registradas");
    }

    // 3. Buscar el consenso (usando 'getConsenso()' del DTO)
    Optional<Consenso> consenso = consensoRepository.findByTipo(coleccionModificada.getNombreAlgoritmo().toLowerCase());
    if (consenso.isEmpty()){
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe en el sistema ese algoritmo de consenso");
    }

    // 4. 👇 Lógica NUEVA: Transformar DTOs de Criterio en Entidades
    List<CriterioColeccion> criteriosDePertenencia = new ArrayList<>();
    for (CriterioConfigInputDTO criterioInput : coleccionModificada.getCriterios()) {

      // A. Buscar la plantilla (Criterio)
      Criterio criterioTemplate = criterioRepository.findById(criterioInput.getCriterioTemplateId())
              .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El criterio " + criterioInput.getCriterioTemplateId() + " no existe."));

      // B. Crear las Respuestas
      List<Respuesta> respuestas = new ArrayList<>();
      if (criterioInput.getRespuestas() != null) {
        for (RespuestaInputDTO respuestaInput : criterioInput.getRespuestas()) {
          ValorCriterio valorCriterio = valorCriterioRepository.findById(respuestaInput.getValorCriterioId())
                  .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "El campo " + respuestaInput.getValorCriterioId() + " no existe."));

          Respuesta respuesta = new Respuesta();
          respuesta.setValorCriterio(valorCriterio);
          respuesta.setRespuesta(respuestaInput.getValor());
          respuestas.add(respuesta);
        }
      }

      // C. Crear la entidad CriterioColeccion
      CriterioColeccion criterioColeccion = new CriterioColeccion();
      criterioColeccion.setCriterio(criterioTemplate);
      criterioColeccion.setRespuestas(respuestas);

      criteriosDePertenencia.add(criterioColeccion);
    }
    // --- Fin de la transformación ---

    // 5. Actualizar los datos de la colección
    coleccionVieja.setTitulo(coleccionModificada.getTitulo());
    coleccionVieja.setDescripcion(coleccionModificada.getDescripcion());
    coleccionVieja.setConsenso(consenso.get());

    // 6. ¡CAMBIO CLAVE! Seteamos la nueva lista.
    // Gracias a `orphanRemoval=true` en Coleccion.java, esto automáticamente
    // borrará los CriterioColeccion antiguos y guardará los nuevos.
    coleccionVieja.setCriteriosDePertenencia(criteriosDePertenencia);

    // 7. Actualizar fuentes (esto también re-filtrará los hechos)
    coleccionVieja.cambiarFuentes(fuentesEncontrados);

    // 8. Guardar la entidad actualizada
    Coleccion coleccionModificado = coleccionRepository.save(coleccionVieja);
    return ColeccionOutputDTO.of(coleccionModificado);
  }

  @Transactional
  @Override
  public void eliminarColeccion(String handle) {

    Coleccion coleccion = (Coleccion) coleccionRepository.findById(handle)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    coleccion.getHechos().clear();
    coleccion.getHechosConsensuados().clear();
    coleccion.getFuentes().clear();

    coleccionRepository.delete(coleccion);
  }

  @Override
  public List<HechoDTO> devolverHechosDeUnaColeccion(String handle, Boolean curada){
    Coleccion coleccion = this.coleccionRepository.findById(handle).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
    );
    //Modo modoDeNavegacion = this.modosDeNavegacion.elegirModo(modoNavegacion);

    if (curada){
      return coleccion.obtenerHechosConsensuados()
          .stream()
          .filter(Hecho::getVigente)
          .map(HechoDTO::of)
          .toList();
    }
    else{
      return coleccion.obtenerHechos()
          .stream()
          .filter(Hecho::getVigente)
          .map(HechoDTO::of)
          .toList();
    }
  }

  @Override
  public List<HechoDTO> devolverHechosDeUnaColeccionFiltrados(String handle, Boolean curada, FiltroDTO filtro){
    Coleccion coleccion = this.coleccionRepository.findById(handle).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
    );
    //Modo modoDeNavegacion = this.modosDeNavegacion.elegirModo(modoNavegacion);

    if (curada){
      return coleccion.obtenerHechosConsensuados()
          .stream()
          .filter(h -> cumpleFiltro(h, filtro))
          .filter(Hecho::getVigente)
          .map(HechoDTO::of)
          .toList();
    }
    else{
      return coleccion.obtenerHechos()
          .stream()
          .filter(h -> cumpleFiltro(h, filtro))
          .filter(Hecho::getVigente)
          .map(HechoDTO::of)
          .toList();
    }
  }

  public boolean cumpleFiltro(Hecho hecho, FiltroDTO filtro) {
    return cumpleFiltroTexto(filtro.getTitulo(), hecho.getTitulo())
        && cumpleFiltroTexto(filtro.getDescripcion(), hecho.getDescripcion())
        && cumpleFiltroTexto(filtro.getCategoria(), hecho.getCategoria().getNombre())
        && cumpleFiltroFecha(filtro.getFechaDesde(), filtro.getFechaHasta(), hecho.getFechaDelAcontecimiento());
}

  private boolean cumpleFiltroTexto(String filtro, String valor) {
    return filtro == null || filtro.isEmpty() || valor.toLowerCase().contains(filtro.toLowerCase());
  }

  private boolean cumpleFiltroFecha(String fechaDesde,
                                    String fechaHasta,
                                    LocalDateTime fechaHecho) {

    // Cambiar formato a yyyy-MM-dd (lo que envía HTML input type="date")
    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    boolean tieneDesde = fechaDesde != null && !fechaDesde.isBlank();
    boolean tieneHasta = fechaHasta != null && !fechaHasta.isBlank();

    if (!tieneDesde && !tieneHasta) {
      return true;
    }

    LocalDateTime fechaD = null;
    LocalDateTime fechaH = null;

    if (tieneDesde) {
      try {
        fechaD = LocalDate.parse(fechaDesde, fmt).atStartOfDay();
      } catch (Exception e) {
        System.err.println("Error parsing fechaDesde: " + fechaDesde + " - " + e.getMessage());
        return true; // Si no se puede parsear, permitir el hecho
      }
    }

    if (tieneHasta) {
      try {
        fechaH = LocalDate.parse(fechaHasta, fmt)
            .atTime(LocalTime.MAX);
      } catch (Exception e) {
        System.err.println("Error parsing fechaHasta: " + fechaHasta + " - " + e.getMessage());
        return true; // Si no se puede parsear, permitir el hecho
      }
    }

    if (tieneDesde && !tieneHasta) {
      return !fechaHecho.isBefore(fechaD);
    }

    if (!tieneDesde && tieneHasta) {
      return !fechaHecho.isAfter(fechaH);
    }

    return !fechaHecho.isBefore(fechaD) && !fechaHecho.isAfter(fechaH);
  }


  /*
  @Transactional
  @Scheduled(cron = "${update.time}")
  public void actualizarColecciones(){
    System.out.println("Actualizando colecciones");

    //TODO: esto implica que el tiempo de actualizacion esta acoplado al metodo de la fuente, lo correcto seria enviarlo como parametro por que la actualizacion es una funcionalidad del agregador
    List <Hecho> hechosNuevos = hechosActualizadosDesdeTodasLasFuentes();

    hechosRepository.saveAll(hechosNuevos);

    List<Hecho> todosLosHechos = hechosRepository.findAll();
    List<Coleccion> colecciones = coleccionRepository.findAll();

    colecciones.forEach(c -> c.actualizarHechos(todosLosHechos));
    coleccionRepository.saveAll(colecciones);
  }

   */

  @Transactional
  @Scheduled(cron = "${update.time}")
  public void actualizarColecciones(){
    System.out.println("Actualizando colecciones");

    List<Hecho> hechosNuevos = hechosActualizadosDesdeTodasLasFuentes();
    if (hechosNuevos.isEmpty()) {
      System.out.println("No se encontraron hechos nuevos.");
      return;
    }

    // --- INICIO DE LA LÓGICA DE NORMALIZACIÓN ---
    // Este es el paso que confirmaste en tu pregunta.
    for (Hecho hechoNuevo : hechosNuevos) {
      if (hechoNuevo.getCategoria() != null && hechoNuevo.getCategoria().getNombre() != null) {
        String nombreCategoria = hechoNuevo.getCategoria().getNombre();

        // Patrón "Buscar o Crear" para normalizar la categoría
        Categoria categoriaPersistida = categoriaRepository.findByNombre(nombreCategoria)
                .orElseGet(() -> categoriaRepository.save(new Categoria(nombreCategoria)));

        hechoNuevo.setCategoria(categoriaPersistida); // Reemplazamos la categoría temporal por la real.
      }
    }

    for (Hecho hechoNuevo : hechosNuevos) {
      Optional<Hecho> hechoExistente = hechosRepository.findByFuenteAndIdOrigen(
              hechoNuevo.getFuente(),
              hechoNuevo.getIdOrigen());

      if (hechoExistente.isPresent()) {
        Long idLocal = hechoExistente.get().getId();
        hechoNuevo.setId(idLocal);
        hechoNuevo.setFechaDeCarga(hechoExistente.get().getFechaDeCarga());
      }

    }
    //TODO ver caso de cuando un hecho no entra a ninguna colección pero se debe actualizar sus valores??
    hechosRepository.saveAll(hechosNuevos);

    List<Hecho> todosLosHechos = hechosRepository.findAll();
    List<Coleccion> colecciones = coleccionRepository.findAll();

    colecciones.forEach(c -> c.actualizarHechos(todosLosHechos));
    coleccionRepository.saveAll(colecciones);
  }

  public List<Hecho> hechosActualizadosDesdeTodasLasFuentes(){
    return Flux.fromIterable(fuenteRepository.findAll())
            .flatMapIterable(f -> f.buscarHechosActualizadosRecientemente(webClient))
            .collectList()
            .block();
  }
  @Override
  public List<HechoDTO> obtenerTodosLosHechosDeColeccion(String handle){
    Coleccion coleccion = this.coleccionRepository.findById(handle).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
    );
    return coleccion.getHechos()
        .stream()
        .map(HechoDTO::of)
        .toList();
  }

  @Override
  public void modificarFuenteDeColeccion(String handle, List<Long> fuenteId){
    List<Fuente> fuentes = this.fuenteRepository.findByIdIn(fuenteId);
    Coleccion coleccion = coleccionRepository.findById(handle).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
    );
    if (!fuentes.isEmpty()) {

    //  List<Fuente> fuentes =  fuenteId.stream().map(f -> this.fuenteRepository.buscarFuente(f)).toList();
      coleccion.cambiarFuentes(fuentes);
    } else {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encuentran registradas esas fuentes");
    }
    try {
      this.refrescarImagenColeccion(coleccion);
    }
    catch (Exception e) {
      e.printStackTrace();
    }
    coleccionRepository.save(coleccion);

  }

  @Override
  public void cambiarAlgoritmoDeConsenso(String handle,String nombreAlgoritmo){
    Coleccion coleccion = coleccionRepository.findById(handle).orElseThrow(
        () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
    );

    Consenso algoritmo = new Default();

    String nombreNormalizado = nombreAlgoritmo.toLowerCase();
    switch(nombreNormalizado){
      case "multiples menciones":
        algoritmo = new MultiplesMenciones();
        coleccion.setConsenso(algoritmo);
        break;
      case "mayoria simple":
        algoritmo = new MayoriaSimple();
        coleccion.setConsenso(algoritmo);
        break;
      case "absoluta":
        algoritmo = new Absoluta();
        coleccion.setConsenso(algoritmo);
        break;
      case "default":
        coleccion.setConsenso(algoritmo);
        break;
      default:
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No existe en el sistema ese algoritmo de consenso");
    }
    consensoRepository.save(algoritmo);
  }
  @Transactional
  @Scheduled(cron = "${low.load.time}")
  public void actualizarHechosConsensuados(){
    System.out.println("Actualizando Hechos consensuados");

    List<Coleccion> colecciones = this.coleccionRepository.findAll();

    Flux.fromIterable(colecciones)
        .doOnNext(Coleccion::actualizarHechosConsensuados)
        .subscribe();

}
@Override
public List<Criterio> obtenerTodosLosCriterios(){
    return criterioRepository.findAll().stream().toList();
  }
  @Override
  public List<Consenso> obtenerTodosLosAlgoritmos(){
    return consensoRepository.findAll().stream().toList();
  }

  @Override
  public Page<ColeccionOutputDTO> obtenerColeccionesPagina(int page, int size){
    Pageable pageable = PageRequest.of(page, size);

    Page<Coleccion> coleccionPage = this.coleccionRepository.findAll(pageable);
    return coleccionPage.map(ColeccionOutputDTO::of);
  }


  public List<ColeccionOutputDTO> buscar(String q, Integer limit) {
    int size = (limit != null && limit > 0) ? limit : 1000;
    var page = coleccionRepository.buscarPorTexto(q, PageRequest.of(0, size, Sort.by("titulo").ascending()));
    System.out.println("=========COLECCIONES========");
    System.out.println(page.stream()
            .map(ColeccionOutputDTO::of) // o tu mapper favorito
            .toList());

    return page.stream()
            .map(ColeccionOutputDTO::of) // o tu mapper favorito
            .toList();

  }

  @Scheduled(cron = "${low.load.time.img}")
  public void actualizarImagenDeColeccion(){

    List <Coleccion> colecciones = this.coleccionRepository.findAll();

    if (colecciones.isEmpty()){
      throw new RuntimeException("No se encontro ninguna coleccion para refrescar la imagen");
    }

    colecciones.forEach(c -> {
      try {
        this.refrescarImagenColeccion(c);}
      catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
      }

    });



  }

  public void refrescarImagenColeccion(Coleccion coleccion) throws IOException {
  try {
    Hecho hecho = coleccion.getHechos().stream()
        .filter(h -> h.getContenidoMultimedia() != null && !h.getContenidoMultimedia().isEmpty())
        .findFirst()
        .orElseThrow(() -> new RuntimeException(
            "La colección " + coleccion.getHandle() + " no tiene hechos con multimedia"));


    String path = hecho.getContenidoMultimedia().get(0).getPath();
    String pathOriginal = coleccion.getPath();

    if (pathOriginal == null){
      coleccion.setPath(path);
    }

    if (pathOriginal != null && coleccion.equals(path)){
      return;
    }

    Path destino = basePath.resolve(path);

    if (Files.exists(destino)){
      Files.delete(destino);
    }

    coleccion.setPath(path);

    ResponseEntity<byte[]> imagen = webClient.get()
        .uri(hecho.getFuente().getUrl() + "/hechos/multimedia/" + path)
        .retrieve()
        .toEntity(byte[].class)
        .block();

    if (imagen == null || !imagen.getStatusCode().is2xxSuccessful() || imagen.getBody() == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Content-Type que vino de la fuente
    MediaType contentType = imagen.getHeaders().getContentType();

    // Deducir por extensión
    MediaType guessed = MediaTypeFactory
        .getMediaType(path)
        .orElse(null);

    // Si vino null o vino octet-stream, usamos el deducido
    if (guessed != null &&
        (contentType == null || MediaType.APPLICATION_OCTET_STREAM.includes(contentType))) {
      contentType = guessed;
    }

    // Fallback final
    if (contentType == null) {
      contentType = MediaType.APPLICATION_OCTET_STREAM;
    }

      this.guardarArchivo(imagen.getBody(), path, contentType.toString());
    }
    catch (Exception e) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
    }
  }


  public void guardarArchivo(byte[] data, String originalFilename, String contentType) throws IOException {

    if (contentType == null ||
        !(contentType.startsWith("image/") || contentType.startsWith("video/"))) {
      throw new IllegalArgumentException(
          "Extensión de archivo no permitida: " + originalFilename);
    }

    if (Files.notExists(basePath)) {
      Files.createDirectories(basePath);
    }

    Path destino = basePath.resolve(originalFilename);

    Files.write(destino, data);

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

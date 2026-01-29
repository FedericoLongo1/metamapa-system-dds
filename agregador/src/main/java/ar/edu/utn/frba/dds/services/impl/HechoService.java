package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dto.input.CategoriaDTO;
import ar.edu.utn.frba.dds.models.dto.output.HechoDTO;
import java.util.Optional;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.models.entities.Info.Etiqueta;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.repositories.*;
import ar.edu.utn.frba.dds.services.IHechoService;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service public class HechoService implements IHechoService {
  private IFuenteRepository fuenteRepository;
  private final WebClient webClient;
  private IEtiquetaRepository etiquetaRepository;
  private IHechoRepository hechosRepository;
  private ICategoriaRepository categoriaRepository;

  HechoService(IFuenteRepository fuenteRepository, IEtiquetaRepository etiquetaRepository, IHechoRepository hechosRepository, ICategoriaRepository categoriaRepository) {
    ExchangeStrategies strategies = ExchangeStrategies.builder()
        .codecs(configurer ->
            configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024) // 10 MB
        )
        .build();

    this.webClient = WebClient.builder()
        .exchangeStrategies(strategies)
        .build();

    this.fuenteRepository = fuenteRepository;
    this.etiquetaRepository = etiquetaRepository;
    this.hechosRepository = hechosRepository;
    this.categoriaRepository = categoriaRepository;
  }

  @Override
  public List<HechoDTO> buscarHechosDeUnaFuente(Long idFuente, String nombreArchivo){
   Fuente fuente = this.fuenteRepository.findById(idFuente).get();

   List<Hecho> hechos = fuente.hechosDesdeFuente(webClient, nombreArchivo); // Bloquea para obtener la lista

    if (hechos == null) {
      return List.of(); // por si el Mono falla silenciosamente
    }

    return hechos.stream()
        .map(HechoDTO::of)
        .toList();
  }

  @Override
    public void etiquetarHecho(Long idHecho, List<String> etiquetas){
        //TODO: verificar que el usuario que realiza la peiticion sea un administrador
        try{
            List<Etiqueta> etiquetasValidas = etiquetaRepository.findByNombreEtiquetaIn(etiquetas);

            Hecho hechoViejo = this.hechosRepository.findById(idHecho).get();
            hechoViejo.agregarEtiqueta(etiquetasValidas);
            hechosRepository.save(hechoViejo);

        } catch(Exception e){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

    }

    @Override
    public void registrarEtiqueta(String nombre){
        this.etiquetaRepository.save(new Etiqueta(nombre));
    }

    @Override
    public Hecho obtenerHechoPorId(Long id){
        return this.hechosRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    @Override
    public List<CategoriaDTO> obtenerCategorias() {
        return this.categoriaRepository
                .findAll()
                .stream()
                .map(CategoriaDTO::of)
                .toList();
    }

  @Override
  public ResponseEntity<byte[]> redirigirMultimediaHecho(Long idHecho, String nombreArchivo) {

    Hecho hecho = this.hechosRepository.findById(idHecho)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    Fuente fuente = this.fuenteRepository.findById(hecho.getFuente().getId())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    ResponseEntity<byte[]> response = webClient.get()
        .uri(fuente.getUrl() + "/hechos/multimedia/" + nombreArchivo)
        .retrieve()
        .toEntity(byte[].class)
        .block();

    if (response == null || !response.getStatusCode().is2xxSuccessful() || response.getBody() == null) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    // Content-Type que vino de la fuente
    MediaType contentType = response.getHeaders().getContentType();

    // Deducir por extensión
    MediaType guessed = MediaTypeFactory
        .getMediaType(nombreArchivo)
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

    return ResponseEntity
        .status(response.getStatusCode())
        .contentType(contentType)
        .body(response.getBody());
  }




}






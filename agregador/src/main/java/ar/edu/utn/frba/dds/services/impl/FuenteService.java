package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dto.input.FuenteDTO;
import ar.edu.utn.frba.dds.models.dto.input.georef.GeoRefResponseDTO;
import ar.edu.utn.frba.dds.models.dto.input.georef.UbicacionGeoRefDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Fuente.FuenteBuilder;
import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Lugar.Localidad;
import ar.edu.utn.frba.dds.models.entities.Lugar.Pais;
import ar.edu.utn.frba.dds.models.entities.Lugar.Provincia;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.models.repositories.ILocalidadRepository;
import ar.edu.utn.frba.dds.models.repositories.IPaisRepository;
import ar.edu.utn.frba.dds.models.repositories.IProvinciaRepository;
import ar.edu.utn.frba.dds.services.IFuenteService;
import java.net.URI;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import jakarta.transaction.Transactional;
import lombok.Data;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

@Data
@Service
public class FuenteService implements IFuenteService {
  private IFuenteRepository fuenteRepository;
  private IHechoRepository hechoRepository;
  private ICategoriaRepository categoriaRepository;
  private final IPaisRepository paisRepository;
  private IProvinciaRepository provinciaRepository;
  private ILocalidadRepository localidadRepository;
  private String urlGeoref = "";
  private WebClient webClient = WebClient.create();
  private final Integer limite;
  private final ExecutorService executor ;


  public FuenteService(IFuenteRepository fuenteRepository, IHechoRepository hechoRepository, ICategoriaRepository categoriaRepository, IProvinciaRepository provinciaRepository,
                       ILocalidadRepository localidadRepository, IPaisRepository paisRepository, @Value("${urlGeoref}") String url,
                       @Value("${limite.lote.localidad}") Integer limite, @Value("${hilos}") Integer hilos) {
    this.urlGeoref = url;
    this.fuenteRepository = fuenteRepository;
    this.hechoRepository = hechoRepository;
    this.categoriaRepository = categoriaRepository;
    this.paisRepository = paisRepository;
    this.provinciaRepository = provinciaRepository;
    this.localidadRepository = localidadRepository;
    this.limite = limite;
    this.executor = Executors.newFixedThreadPool(hilos);
  }


  @Override
  @Transactional
  public void crearFuente(FuenteDTO fuenteACrear) {
    Fuente nuevaFuente = FuenteBuilder.build(fuenteACrear.getUrl(),fuenteACrear.getFuente());
    fuenteRepository.save(nuevaFuente);

    List<Hecho> hechosACargar = nuevaFuente.hechosDesdeFuente(webClient,"");

    if (hechosACargar.size() < limite) {
      for (Hecho hecho : hechosACargar) {

        String nombreCategoria = hecho.getCategoria().getNombre();
        Categoria categoria = categoriaRepository.findByNombre(nombreCategoria)
            .orElseGet(() -> categoriaRepository.save(new Categoria(nombreCategoria)));
        hecho.setCategoria(categoria);

        consultarLocalidadHecho(hecho);

      }

    } else {
      for (Hecho hecho : hechosACargar) {

        String nombreCategoria = hecho.getCategoria().getNombre();
        Categoria categoria = categoriaRepository.findByNombre(nombreCategoria)
            .orElseGet(() -> categoriaRepository.save(new Categoria(nombreCategoria)));
        hecho.setCategoria(categoria);

      }
    }
    hechoRepository.saveAll(hechosACargar);

  }

  @Transactional
  public void consultarLocalidadHecho(Hecho hecho){
    try {

      URI uri = UriComponentsBuilder.fromHttpUrl(urlGeoref)
          .queryParam("lat", hecho.getLugarDelAcontecimiento().getLatitud())
          .queryParam("lon", hecho.getLugarDelAcontecimiento().getLongitud())
          .queryParam("aplanar", "true")
          .queryParam("campos", "estandar")
          .build()
          .toUri();

      GeoRefResponseDTO response = this.webClient.get()
          .uri(uri)
          .retrieve()
          .bodyToMono(GeoRefResponseDTO.class)
          .block();

      UbicacionGeoRefDTO ubicacionDTO = response.getUbicacion();

      Pais argentina = paisRepository.findByNombre("Argentina");

      String nombreProvincia = ubicacionDTO.getProvincia_nombre();
      Provincia provincia = provinciaRepository.findByNombre(nombreProvincia)
          .orElseGet(() -> {
            Provincia nueva = new Provincia(nombreProvincia);
            nueva.setPais(argentina);
            return provinciaRepository.save(nueva);
          });

      Localidad localidad = localidadRepository.findByNombreAndProvincia(ubicacionDTO.getDepartamento_nombre(), provincia)
          .orElseGet(() -> {
            Localidad nueva = new Localidad(ubicacionDTO.getDepartamento_nombre());
            nueva.setProvincia(provincia);
            return localidadRepository.save(nueva);
          });

      hecho.getLugarDelAcontecimiento().setLocalidad(localidad);
    } catch (Exception e) {
      e.printStackTrace();
      // throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error buscando la localidad del hecho");
    }
  }

@Scheduled(cron = "${cargarLocalidad}")
  public void buscarLocalidadesPendientes(){
    List<Hecho> hechos = this.hechoRepository.findTop1000ByLugarDelAcontecimiento_Localidad(null);

    List<CompletableFuture<Void>> futures = hechos.stream()
      .map(hecho -> CompletableFuture.runAsync(() -> localidadPendienteDeUnHecho(hecho), executor))
      .toList();

    CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
  }

  private void localidadPendienteDeUnHecho(Hecho hecho) {
    try {
      consultarLocalidadHecho(hecho);
      hechoRepository.save(hecho);
    } catch (Exception e){
      e.printStackTrace();
    }
  }

  @Override
  public List<Fuente> obtenerFuentes(){
    return this.fuenteRepository.findAll().stream().toList();
  }

  @Override
  public Fuente buscarFuentePorIdYTipo(Long id, String tipo){
    return this.fuenteRepository.findFuenteByIdAndTipoFuente(id, tipo);
  }

}

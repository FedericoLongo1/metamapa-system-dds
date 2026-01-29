package ar.edu.utn.frba.dds.services.impl;

import ar.edu.utn.frba.dds.models.dto.input.RequestModificacionDTO;
import ar.edu.utn.frba.dds.models.dto.output.SolicitudDeEliminacionOutputDTO;
import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Solicitud.*;
import ar.edu.utn.frba.dds.models.repositories.IEstadoSolicitudRepository;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.ISolicitudesDeEliminacionRepository;
import ar.edu.utn.frba.dds.services.ISolicitudService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SolicitudService implements ISolicitudService {
      private final WebClient.Builder builder;
      private final ISolicitudesDeEliminacionRepository solicitudesDeEliminacionRepository;
      private final IHechoRepository hechoRepository;
      private final IEstadoSolicitudRepository estadoSolicitudRepository;
      private final IFuenteRepository fuenteRepository;


    public SolicitudService(ISolicitudesDeEliminacionRepository solicitudesDeEliminacionRepository, IHechoRepository hechoRepository, IEstadoSolicitudRepository estadoSolicitudRepository, IFuenteRepository fuenteRepository, WebClient.Builder builder) {
         this.solicitudesDeEliminacionRepository = solicitudesDeEliminacionRepository;
         this.hechoRepository = hechoRepository;
         this.estadoSolicitudRepository = estadoSolicitudRepository;
         this.fuenteRepository = fuenteRepository;
         this.builder = builder;
     }

     public List<SolicitudDeEliminacionOutputDTO> obtenerSolicitudes(){
        List<SolicitudDeEliminacion> solicitudes = this.solicitudesDeEliminacionRepository.findAll();
        return solicitudes.stream().map(SolicitudDeEliminacionOutputDTO::of).toList();
     }

    public void solicitarEliminar(Long id_hecho, String contenido) {
        if (Motivo.esAdecuadamenteFundado(new Motivo(contenido)) ) {
            Hecho hecho = this.hechoRepository.findById(id_hecho).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND)
            );

            SolicitudDeEliminacion nuevaSolicitud = SolicitudDeEliminacion.of(hecho, contenido);

            //TODO: revisar que no guarde la solicitud si no pasa los filtros o ver si almacenarla igual pero rechazarla
            //this.solicitudesDeEliminacionRepository.save(nuevaSolicitud);
            FiltroSpam.evaluarSolicitud(nuevaSolicitud);
            EstadoSolicitud estado = nuevaSolicitud.getEstadoActual();
            estado.setSolicitudDeEliminacion(nuevaSolicitud);
            //TODO: implementar repo estado solicitud

            solicitudesDeEliminacionRepository.save(nuevaSolicitud);
            estadoSolicitudRepository.save(estado);
        }else{
            throw new IllegalArgumentException
                    ("La solicitud no fue admitida: el motivo debe tener al menos 500 caracteres.");
        }
    }

    @Transactional
    public void aceptarSolicitud(Long id_administrador, Long idSolicitud) {
        SolicitudDeEliminacion solicitud = this.solicitudesDeEliminacionRepository
                .findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));
        /*if (!this.pasaron24horas(solicitud)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aun no pasaron 24 horas");
        }
         */

        // Cambiar estado
        solicitud.cambiarEstado(Estados_Posibles.ACEPTADA, id_administrador);
        // Cambiar vigencia del hecho
        solicitud.getHecho().cambiarVigencia(false);
        // IMPORTANTE: Guardar SOLO la solicitud con cascade
        solicitudesDeEliminacionRepository.save(solicitud);
    }

    @Transactional
    public void rechazarSolicitud(Long id_administrador, Long idSolicitud) {
        SolicitudDeEliminacion solicitud = this.solicitudesDeEliminacionRepository
                .findById(idSolicitud)
                .orElseThrow(() -> new RuntimeException("Solicitud no encontrada"));
        /*if (!this.pasaron24horas(solicitud)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Aun no pasaron 24 horas");
        }
         */


        // Cambiar estado
        solicitud.cambiarEstado(Estados_Posibles.RECHAZADA, id_administrador);
        // Cambiar vigencia del hecho
        solicitud.getHecho().cambiarVigencia(true);
        // IMPORTANTE: Guardar SOLO la solicitud con cascade
        solicitudesDeEliminacionRepository.save(solicitud);
    }

@Override
    public void manejarSolicitud(Long id_administrador, Long idSolicitud, String estado){
        String estadoNormalizado = estado.toLowerCase();
        if(Objects.equals(estadoNormalizado, "aceptada")){
            aceptarSolicitud(id_administrador, idSolicitud);
            return;
        }
        if (Objects.equals(estadoNormalizado, "rechazada")) {
            rechazarSolicitud(id_administrador, idSolicitud);
            return;
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ese estado no existe en el sistema");
    }

    public boolean pasaron24horas(SolicitudDeEliminacion solicitud) {
        Duration duracion = Duration.between(solicitud.getEstadoActual().getFecha(), LocalDateTime.now());
        return duracion.toHours() >= 24; //cambiar para probar que funciona el manejo de las solicitudes
    }

    @Override
    public SolicitudDeEliminacionOutputDTO obtenerSolicitudDeEliminacionPorId(Long id){
  SolicitudDeEliminacion solicitudDeEliminacion = this.solicitudesDeEliminacionRepository.findById(id)
      .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitud de eliminación no encontrada"));

      return SolicitudDeEliminacionOutputDTO.of(solicitudDeEliminacion);

    }


  @Override
  public void redirigirModificacion(RequestModificacionDTO modificacion,
                                    List<MultipartFile> archivos) {

    Hecho hecho = this.hechoRepository.findById(modificacion.getId())
        .orElseThrow(() -> new RuntimeException("Hecho no encontrado"));

    Fuente fuente = this.fuenteRepository
        .findFuenteByIdAndTipoFuente(hecho.getFuente().getId(), "DINAMICA");

    RequestModificacionDTO requestAMandar =
        new RequestModificacionDTO(hecho.getIdOrigen(), modificacion.getCambios());

    MultipartBodyBuilder builder = new MultipartBodyBuilder();
    builder.part("datos", requestAMandar)
        .contentType(MediaType.APPLICATION_JSON);

    if (archivos != null && !archivos.isEmpty()) {
      for (MultipartFile file : archivos) {
        builder.part("multimedia", file.getResource())
            .filename(file.getOriginalFilename())
            .contentType(MediaType.parseMediaType(file.getContentType()));
      }
    }

    WebClient webClient = this.builder.baseUrl(fuente.getUrl()).build();

    webClient.post()
        .uri("/solicitud")
        .body(BodyInserters.fromMultipartData(builder.build()))  // ✅
        .retrieve()
        .bodyToMono(Void.class)
        .block();
  }





}

package ar.edu.utn.frba.dds.services.entities;

import ar.edu.utn.frba.dds.models.entities.Fuente.*;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.Solicitud.EstadoSolicitud;
import ar.edu.utn.frba.dds.models.entities.Solicitud.Estados_Posibles;
import ar.edu.utn.frba.dds.models.entities.Solicitud.SolicitudDeEliminacion;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.ISolicitudesDeEliminacionRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.SolicitudesDeEliminacionRepository;
import ar.edu.utn.frba.dds.services.ISolicitudService;
import ar.edu.utn.frba.dds.services.impl.SolicitudService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SolicitudServiceTest {
    /*
    private Hecho hecho1;
    private Hecho hecho2;
    private Fuente fuente;
    private IHechoRepository hechoRepository;
    private ISolicitudService solicitudesService;
    private ISolicitudesDeEliminacionRepository solicitudesDeEliminacionRepository;


    @BeforeEach
    public void init(){
       fuente = FuenteBuilder.build("hola123", "estatica");
        this.hecho1 = Hecho.of(1, "Caída de aeronave impacta en Olavarría",
                "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
                , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
        this.hecho2 = Hecho.of(2, "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. El incidente dejó a varios sectores sin comunicación. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio"
                , "Accidente con maquinaria industrial", -37.345571, -70.241485, LocalDate.parse("16/08/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente);
      this.hechoRepository = new HechoRepository();
        this.hechoRepository.save(hecho1);
        this.hechoRepository.save(hecho2);
        this.solicitudesDeEliminacionRepository = new SolicitudesDeEliminacionRepository();
        this.solicitudesService = new SolicitudService(solicitudesDeEliminacionRepository, this.hechoRepository);
    }

    @Test
    @DisplayName("Creación de solicitud de eliminación correcto")
    void solicitudDeEliminacionCorrecto() {
        String contenido = "x".repeat(500); // motivo válido

        solicitudesService.solicitarEliminar(1, contenido);

        SolicitudDeEliminacion solicitudAgregada = solicitudesDeEliminacionRepository.buscarSolEliminacionPorID(1);

        Assertions.assertEquals(contenido, solicitudAgregada.getMotivo().getContenido());
    }
    @Test
    @DisplayName("No se puede crear una soli de eliminacion")
    void solicitudDeEliminacionIncorrectoDebidoAlMotivo() {
        String contenido = "x".repeat(400); // motivo válido

        Assertions.assertThrows(IllegalArgumentException.class, () ->
                solicitudesService.solicitarEliminar(1, contenido)
        );
    }
    @Test
    @DisplayName("Solicitud de eliminación pasa a estar en spam")
    //TODO falta arreglar, no entiendo porque no cambia el estado a RECHAZADA en su estadoaActual
    void solicitudDeEliminacionPasaAEstarEnSpam() {
        String contenido = "x".repeat(500) + "noooooooooooooo me gustaaaaaaaaa esteeeeeeeeeee hechooooooooooooooo";

        solicitudesService.solicitarEliminar(1, contenido);

        SolicitudDeEliminacion solicitudAgregada = solicitudesDeEliminacionRepository.buscarSolEliminacionPorID(1);

        Assertions.assertEquals(contenido, solicitudAgregada.getMotivo().getContenido());
        Assertions.assertEquals(Estados_Posibles.RECHAZADA , solicitudAgregada.getEstadoActual().getEstado());
    }

    @Test
    @DisplayName("Aceptar solicitud después de 24 horas cambia estado y actualiza fuente")
    void aceptarSolicitudCorrectamente() {
        String contenido = "x".repeat(500);
        Fuente fuenteSpy = Mockito.spy(FuenteProxy.of("url", TipoFuente.PROXY));
        hecho1.setFuente(fuenteSpy);
        Mockito.doNothing().when(fuenteSpy).actualizarVigenciaHecho(Mockito.any(), Mockito.any());

        EstadoSolicitud estado = new EstadoSolicitud();
        estado.setFecha(LocalDateTime.now().minusHours(25));
        SolicitudDeEliminacion solicitud = SolicitudDeEliminacion.of(hecho1,contenido);
        solicitud.setEstadoActual(estado);
        solicitudesDeEliminacionRepository.agregarSolicitud(solicitud);

        solicitudesService.aceptarSolicitud(1001L, 1L);

        Assertions.assertEquals(Estados_Posibles.ACEPTADA, solicitud.getEstadoActual().getEstado());
        Assertions.assertFalse(hecho1.estaVigente());
    }

    /*
    @Test
    void solicitarEliminar_motivoInvalido_lanzaExcepcion() {
        Hecho hecho = crearHechoPersistido();
        String contenido = "motivo corto";

        assertThrows(IllegalArgumentException.class, () ->
                solicitudService.solicitarEliminar(hecho, contenido)
        );
    }
     */

}

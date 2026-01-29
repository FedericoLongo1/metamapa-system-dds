package ar.edu.utn.frba.dds.fuentedinamicaservice;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.EstadoRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.HechoModificado;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.*;
import ar.edu.utn.frba.dds.fuentedinamicaservice.service.impl.SolicitudService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

@SpringBootTest
class SolicitudServiceTests {

    private Hecho hechoModificable;
    private Hecho hechoNoModificable;
    private Hecho hecho3;
    private Hecho hecho4;
    private Hecho hecho5;

    @Value("7")
    private Integer limiteDias;

    private IHechoRepository hechosRepository;
    private ICategoriaRepository categoriaRepository;
    private ISolicitudDeModificacionRepository solicitudDeModificacionRepository;
    private SolicitudService solicitudService;
    private ICambiosRepository cambiosRepository;
    private ISugerenciaSolicitudRepository sugerenciaRepository;

    @Test
    void contextLoads() {

    }
//TODO: arreglar tests despues de los cambios implementados
    @BeforeEach
    public void init(IHechoRepository hechoRepository,ICategoriaRepository categoriaRepository, ICambiosRepository cambiosRepository, ISolicitudDeModificacionRepository solicitudDeModificacionRepository , ISugerenciaSolicitudRepository sugerenciaRepository){
        this.hechosRepository = hechoRepository;
        this.categoriaRepository = categoriaRepository;
        this.solicitudDeModificacionRepository = solicitudDeModificacionRepository;
        this.cambiosRepository = cambiosRepository;
        this.sugerenciaRepository = sugerenciaRepository;

        this.solicitudService = new SolicitudService(this.hechosRepository,this.solicitudDeModificacionRepository,this.categoriaRepository, cambiosRepository, sugerenciaRepository,this.limiteDias);
        //  this.etiquetaRepository.agregarEtiqueta("Accidente");
      //  this.etiquetaRepository.agregarEtiqueta("Catastrofe");

        this.hechoModificable = Hecho.of("Caída de aeronave impacta en Olavarría",
                "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
                , "Caída de aeronave", -36.868375, -60.343297, LocalDateTime.now().minusDays(10));
        this.hechoNoModificable = Hecho.of("Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. El incidente dejó a varios sectores sin comunicación. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio"
                , "Accidente con maquinaria industrial", -37.345571, -70.241485, LocalDateTime.now().minusYears(1));
        this.hechoNoModificable.setFechaDeCarga(LocalDateTime.now().minusDays(10));
        this.hecho3 = Hecho.of("Caída de aeronave impacta en Venado Tuerto, Santa Fe",
                "Grave caída de aeronave ocurrió en las inmediaciones de Venado Tuerto, Santa Fe. El incidente destruyó viviendas y dejó a familias evacuadas. Autoridades nacionales se han puesto a disposición para brindar asistencia."
                , "Caída de aeronave", -33.768051, -61.921032, LocalDateTime.now().minusYears(2));
        this.hecho4 = Hecho.of("Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aire",
                "Grave accidente en paso a nivel ocurrió en las inmediaciones de Pehuajó, Buenos Aires. El incidente generó preocupación entre las autoridades provinciales. El Ministerio de Desarrollo Social está brindando apoyo a los damnificados."
                , "Accidente en paso a nivel", -35.855811, -61.940589, LocalDateTime.now().minusYears(3));
        this.hecho5 = Hecho.of("Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
                , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDateTime.now().minusYears(5));


    }
    @Test
    @DisplayName("Modificar hechos correctamente y estado aceptado")
    void modificarHechoBasico() {

        HechoModificado modificaciones = new HechoModificado();
        modificaciones.setTitulo("Nuevo título");
        modificaciones.setDescripcion("Nueva descripción");

        hechosRepository.save(hechoModificable);

        solicitudService.modificarHecho(hechoModificable, modificaciones, null, EstadoRevision.ACEPTADO, null);

        Assertions.assertEquals("Nuevo título", hechoModificable.getTitulo());
        Assertions.assertEquals("Nueva descripción", hechoModificable.getDescripcion());
        Assertions.assertEquals(EstadoRevision.ACEPTADO, hechoModificable.getEstadoRevision());
    }
    @Test
    @DisplayName("Rechazar modificación porque no cumple con el dia de limites")
    void modificarHechoRechazado() {

        HechoModificado modificaciones = new HechoModificado();
        modificaciones.setTitulo("Nuevo título");
        modificaciones.setDescripcion("Nueva descripción");

        hechoNoModificable.setEstadoRevision(EstadoRevision.RECHAZADO);
        hechosRepository.save(hechoNoModificable);


        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            solicitudService.modificarHecho(hechoNoModificable, modificaciones, null, EstadoRevision.ACEPTADO, null);
        });

    }

}
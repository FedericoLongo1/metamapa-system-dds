package ar.edu.utn.frba.dds.dataInitializer;

import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.TipoValor;
import ar.edu.utn.frba.dds.models.entities.Info.criterios.ValorCriterio;
import ar.edu.utn.frba.dds.models.entities.Info.impl.CriterioFecha;
import ar.edu.utn.frba.dds.models.entities.Lugar.Pais;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.*;
import ar.edu.utn.frba.dds.models.repositories.IColeccionRepository;
import ar.edu.utn.frba.dds.models.repositories.IConsensoRepository;
import ar.edu.utn.frba.dds.models.repositories.ICriterioRepository;
import ar.edu.utn.frba.dds.models.repositories.IPaisRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatosIniciales {

    private final IColeccionRepository coleccionRepository;
    private final ICriterioRepository criterioRepository;
    private final IConsensoRepository consensoRepository;
    private final IPaisRepository paisRepository;

    public DatosIniciales(IColeccionRepository coleccionRepository, ICriterioRepository criterioRepository, IConsensoRepository consensoRepository, IPaisRepository paisRepository) {
        this.coleccionRepository = coleccionRepository;
        this.criterioRepository = criterioRepository;
        this.consensoRepository = consensoRepository;
        this.paisRepository = paisRepository;
    }


    @PostConstruct
    public void cargarDatos() {

        // 1. Crear los CAMPOS (ValorCriterio) que los criterios pueden necesitar
        // Estos son los "inputs" que le pediremos al usuario
        ValorCriterio vcFechaDesde = new ValorCriterio("fecha_desde", "Fecha de Inicio", TipoValor.DATE);
        ValorCriterio vcFechaHasta = new ValorCriterio("fecha_hasta", "Fecha de Fin", TipoValor.DATE);

        // 2. Crear las PLANTILLAS de Criterio

        // Plantilla 1: "Filtrar por rango de fechas"
        CriterioFecha templateFiltroFechas = new CriterioFecha();
        templateFiltroFechas.setNombre("Filtrar por rango de fechas");
        // Este criterio necesita los dos campos de fecha:
        templateFiltroFechas.setCamposRequeridos(List.of(vcFechaDesde, vcFechaHasta));


        List<Criterio> criterios = List.of(templateFiltroFechas);
        criterioRepository.saveAll(criterios); // <-- AHORA SÍ guardas las plantillas
        //Defino los consensos posibles, igualmente se debe hacer con interfaces porque es stateless
        Consenso consensoDefault = new Default();
        Consenso consensoAbsoluta = new Absoluta();
        Consenso consensoMayoriaSimple =  new MayoriaSimple();
        Consenso consensoMultiplesMenciones = new MultiplesMenciones();
        List<Consenso> consensos = List.of(consensoDefault,consensoAbsoluta, consensoMayoriaSimple,consensoMayoriaSimple, consensoMultiplesMenciones);
        Coleccion coleccion1 = Coleccion.of("coleccion1", "descripcion1");
        coleccion1.setConsenso(consensoDefault);
        //coleccion1.setCriteriosDePertenencia(criterios); TODO: descomentar
        Coleccion coleccion2 = Coleccion.of("coleccion2", "descripcion2");
        coleccion2.setConsenso(consensoDefault);


        List<Coleccion> colecciones = List.of(coleccion1, coleccion2);

        Pais pais = new Pais("Argentina", "ARG");

        paisRepository.save(pais);
        criterioRepository.saveAll(criterios);
        coleccionRepository.saveAll(colecciones);
        consensoRepository.saveAll(consensos);

        System.out.println("✅ Data iniciales cargadas");

    }
}

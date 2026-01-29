package ar.edu.utn.frba.dds.services.impl.navegacion.StrategyConsenso;

import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.Absoluta;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.MayoriaSimple;
import ar.edu.utn.frba.dds.models.entities.TemplateConsenso.MultiplesMenciones;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.mockito.Mockito.*;

class ConsensosTests {
    private Coleccion coleccion;
    private List<Fuente> fuentesR;
    private List<Hecho> hechosR;
    private Hecho hecho1;
    private Hecho hecho2;
    private Hecho hecho3;
    private Hecho hecho4;
    private Hecho hecho5;
    private Hecho hecho6;
    private Hecho hecho7;
    private Hecho hecho8;
    private Fuente fuente1;
    private Fuente fuente2;
    private Fuente fuente3;
    private Fuente fuente4;
    private Fuente fuente5;
    private Fuente fuente6;
    private Fuente fuente7;

    @BeforeEach
    void init(){
        fuente1 = mock(Fuente.class);
        fuente2 = mock(Fuente.class);
        fuente3 = mock(Fuente.class);
        fuente4 = mock(Fuente.class);
        fuente5 = mock(Fuente.class);
        fuente6 = mock(Fuente.class);
        fuente7 = mock(Fuente.class);

        this.hecho1 = Hecho.of(1,"Caída de aeronave impacta en Olavarría",
                "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
                , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente1);
        this.hecho2 = Hecho.of(2, "Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
                "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. El incidente dejó a varios sectores sin comunicación. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio"
                , "Accidente con maquinaria industrial", -37.345571, -70.241485, LocalDate.parse("16/08/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente2);
        this.hecho3 = Hecho.of(3,"Caída de aeronave impacta en Venado Tuerto, Santa Fe",
                "Grave caída de aeronave ocurrió en las inmediaciones de Venado Tuerto, Santa Fe. El incidente destruyó viviendas y dejó a familias evacuadas. Autoridades nacionales se han puesto a disposición para brindar asistencia."
                , "Caída de aeronave", -33.768051, -61.921032, LocalDate.parse("08/08/2008", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente3);
        this.hecho4 = Hecho.of(4,"Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aire",
                "Grave accidente en paso a nivel ocurrió en las inmediaciones de Pehuajó, Buenos Aires. El incidente generó preocupación entre las autoridades provinciales. El Ministerio de Desarrollo Social está brindando apoyo a los damnificados."
                , "Accidente en paso a nivel", -35.855811, -61.940589, LocalDate.parse("27/01/2020", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente4);
        this.hecho5 = Hecho.of(5, "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
                , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente5);
        this.hecho6 = Hecho.of(5, "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Tiene el mismo titulo pero valores totalmente diferentes a los demas"
                , "Esta es la traidora", -25.780008, -70.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente6);
        this.hecho7 = Hecho.of(5, "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
                , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente7);
        this.hecho8 = Hecho.of(5, "Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
                "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
                , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")), fuente1);

        fuentesR = List.of(fuente1, fuente2, fuente3, fuente4, fuente5, fuente6, fuente7);
        hechosR = List.of(hecho1,hecho2,hecho3,hecho4,hecho5,hecho6,hecho7,hecho8);

        coleccion = Coleccion.of("AAaaaa", "BBbbb");
        coleccion.cambiarFuentes(fuentesR);
        coleccion.agregarHechos(hechosR);

    }

    //Esta bien que esto falle porque hay un hechocon el mismo titulo pero diferente descripcion(hecho6)
    @Test
    @DisplayName("Hechos Consensuados Multiples Menciones devuelve una lista vacía ya que un hecho tiene el mismo titulo pero diferentes valores")
    public void multiplesMenciones(){
        coleccion.setConsenso(new MultiplesMenciones());
        coleccion.actualizarHechosConsensuados();
        Assertions.assertEquals(coleccion.obtenerHechosConsensuados(), List.of());
    }

    @Test
    @DisplayName("Hechos Consensuados Mayoria Simple devuelven los 3 hechos que tienen los mismos atributos")
    public void mayoriaSimple(){
        coleccion.setConsenso(new MayoriaSimple());
        coleccion.actualizarHechosConsensuados();
        Assertions.assertEquals(List.of(hecho5, hecho7, hecho8), coleccion.obtenerHechosConsensuados());
    }

    @Test
    @DisplayName("Hechos Consensuados Absolutos no devuelve nada")
    public void absoluta(){
        coleccion.setConsenso(new Absoluta());
        coleccion.actualizarHechosConsensuados();
        Assertions.assertEquals(List.of(), coleccion.obtenerHechosConsensuados());
    }

    @Test
    @DisplayName("Hechos Consensuados Absolutos con mismos atributos los devuelve ")
    public void absoluta2(){
        coleccion.cambiarFuentes(List.of(fuente1, fuente7));
        coleccion.agregarHechos(List.of(hecho7, hecho8));
        coleccion.setConsenso(new Absoluta());
        coleccion.actualizarHechosConsensuados();
        Assertions.assertEquals(List.of(hecho7,hecho8), coleccion.obtenerHechosConsensuados());
    }
}
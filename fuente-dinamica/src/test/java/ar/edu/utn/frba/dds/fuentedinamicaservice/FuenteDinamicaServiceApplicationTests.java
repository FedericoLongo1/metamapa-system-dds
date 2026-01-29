package ar.edu.utn.frba.dds.fuentedinamicaservice;
/*
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.input.HechoDTOInput;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output.HechoDTOOutput;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Solicitud.EstadoRevision;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.ICategoriaRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.IEtiquetaRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.impl.CategoriaRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.impl.EtiquetaRepository;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.impl.HechosRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest
class FuenteDinamicaServiceApplicationTests {

  private Hecho hecho1;
  private Hecho hecho2;
  private Hecho hecho3;
  private Hecho hecho4;
  private Hecho hecho5;
  private HechoDTOInput DTOhecho1;

  private IHechoRepository hechosRepository;
  private IEtiquetaRepository etiquetaRepository;
  private ICategoriaRepository categoriaRepository;

  private FuenteDinamicaService fuenteDinamicaService;
  
  @Test
  void contextLoads() {

  }

  @BeforeEach
  public void init(){
    this.hechosRepository = new HechosRepository();
    this.etiquetaRepository = new EtiquetaRepository();
    this.categoriaRepository = new CategoriaRepository();
    this.fuenteDinamicaService = new FuenteDinamicaService(this.hechosRepository, this.etiquetaRepository,this.categoriaRepository);

    this.etiquetaRepository.agregarEtiqueta("Accidente");
    this.etiquetaRepository.agregarEtiqueta("Catastrofe");

    this.hecho1 = Hecho.of("Caída de aeronave impacta en Olavarría",
        "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
        , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    this.hecho2 = Hecho.of("Serio incidente: Accidente con maquinaria industrial en Chos Malal, Neuquén",
        "Un grave accidente con maquinaria industrial se registró en Chos Malal, Neuquén. El incidente dejó a varios sectores sin comunicación. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio"
        , "Accidente con maquinaria industrial", -37.345571, -70.241485, LocalDate.parse("16/08/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    this.hecho3 = Hecho.of("Caída de aeronave impacta en Venado Tuerto, Santa Fe",
        "Grave caída de aeronave ocurrió en las inmediaciones de Venado Tuerto, Santa Fe. El incidente destruyó viviendas y dejó a familias evacuadas. Autoridades nacionales se han puesto a disposición para brindar asistencia."
        , "Caída de aeronave", -33.768051, -61.921032, LocalDate.parse("08/08/2008", DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    this.hecho4 = Hecho.of("Accidente en paso a nivel deja múltiples daños en Pehuajó, Buenos Aire",
        "Grave accidente en paso a nivel ocurrió en las inmediaciones de Pehuajó, Buenos Aires. El incidente generó preocupación entre las autoridades provinciales. El Ministerio de Desarrollo Social está brindando apoyo a los damnificados."
        , "Accidente en paso a nivel", -35.855811, -61.940589, LocalDate.parse("27/01/2020", DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    this.hecho5 = Hecho.of("Devastador Derrumbe en obra en construcción afecta a Presidencia Roque Sáenz Peña",
        "Un grave derrumbe en obra en construcción se registró en Presidencia Roque Sáenz Peña, Chaco. El incidente generó preocupación entre las autoridades provinciales. El intendente local se ha trasladado al lugar para supervisar las operaciones."
        , "Derrumbe en obra en construcción", -26.780008, -60.458782, LocalDate.parse("04/06/2016", DateTimeFormatter.ofPattern("dd/MM/yyyy")));

    this.DTOhecho1 = HechoDTOInput.of("Caída de aeronave impacta en Olavarría", "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
        , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), 1);
  }

  @Test
  @DisplayName("El servicio almacena un Hecho a partir de un DTO")
  public void guardarHecho(){
    this.fuenteDinamicaService.subirHecho(this.DTOhecho1);
    Assertions.assertEquals(1, this.hechosRepository.obtenerHechos().size());
  }

  @Test
  @DisplayName("El servicio devuelve todos los hechos")
  public void devolverHechos(){
    this.fuenteDinamicaService.subirHecho(this.DTOhecho1);
    this.fuenteDinamicaService.devolverHechos();
    Assertions.assertEquals("Caída de aeronave impacta en Olavarría", this.fuenteDinamicaService.devolverHechos().get(0).getTitulo());
  }

  @Test
  @DisplayName("El servicio modifica un hecho a partir de un ID")
  public void modificarHechoPorID(){

    HechoDTOInput unHecho = HechoDTOInput.of("OZUNA", "Grave caída de aeronave ocurrió en las inmediaciones de Olavarría, Buenos Aires. El incidente provocó pánico entre los residentes locales. Voluntarios de diversas organizaciones se han sumado a las tareas de auxilio."
        , "Caída de aeronave", -36.868375, -60.343297, LocalDate.parse("29/11/2001", DateTimeFormatter.ofPattern("dd/MM/yyyy")), 2);
    this.fuenteDinamicaService.subirHecho(unHecho);

    this.fuenteDinamicaService.modificarHecho(1, this.DTOhecho1);
    Assertions.assertEquals("Caída de aeronave impacta en Olavarría", this.hechosRepository.obtenerHechos().get(0).getTitulo());
  }

  @Test
  @DisplayName("Modificar estado de revision de un hecho")
  public void modificarEstadoHecho(){
    this.fuenteDinamicaService.subirHecho(this.DTOhecho1);
    this.fuenteDinamicaService.actualizarEstadoRevision(1,"aceptado");
    Assertions.assertEquals(EstadoRevision.ACEPTADO, this.hechosRepository.obtenerHechos().get(0).getEstadoRevision());

  }

  @Test
  @DisplayName("Etiquetar un hecho")

  public void etiquetarHecho(){
    this.fuenteDinamicaService.subirHecho(this.DTOhecho1);
    List<String> etiquetas = List.of("Accidente", "Catastrofe");
    this.fuenteDinamicaService.etiquetarHecho(1, etiquetas);

    HechoDTOOutput unHecho = this.fuenteDinamicaService.devolverHechos().get(0);

    Assertions.assertTrue(unHecho.getEtiquetas().containsAll(etiquetas));
  }

  }
*/
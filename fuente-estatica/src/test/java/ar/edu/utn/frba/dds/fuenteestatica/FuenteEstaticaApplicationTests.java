package ar.edu.utn.frba.dds.fuenteestatica;

import ar.edu.utn.frba.dds.FuenteEstaticaApplication;
import ar.edu.utn.frba.dds.models.repositories.IArchivoRepository;
import ar.edu.utn.frba.dds.models.repositories.IHechoRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.ArchivoRepository;
import ar.edu.utn.frba.dds.models.repositories.impl.HechoRepository;
import ar.edu.utn.frba.dds.services.IArchivoService;
import ar.edu.utn.frba.dds.services.impl.ArchivoService;
import ar.edu.utn.frba.dds.services.impl.HechoService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;


@SpringBootTest(classes = FuenteEstaticaApplication.class)
//@SpringBootTest
class FuenteEstaticaApplicationTests {
    private IArchivoRepository archivoRepository;
    private IHechoRepository hechosRepository;
    private IArchivoService archivoService;
    private HechoService hechoService;

    @BeforeEach
    public void init(IHechoRepository hechosRepository) {
        this.archivoRepository = new ArchivoRepository();
        this.hechosRepository = hechosRepository;

        this.archivoService = new ArchivoService(archivoRepository,hechosRepository);
        this.hechoService = new HechoService(archivoRepository, hechosRepository, "1");
    }

    @DisplayName("Cargamos un archivo nuevo")
    @Test
    public void cargarUnNuevoArchivo(){
        this.archivoService.cargarArchivo("aguante.Lomonaco.csv");
        Assertions.assertFalse(archivoRepository.buscarArchivos().isEmpty());
    }

    @DisplayName("Ver hechos de un archivo")
    @Test
    public void verHechosDeUnArchivo(){
        this.archivoService.cargarArchivo("C:\\Users\\vicen\\Desktop\\wn\\facuCosas\\DDS\\Proyectos\\TPGrupal\\2025-tpa-ma-ma-grupo-23\\fuente-estatica\\src\\main\\java\\ar\\edu\\utn\\frba\\dds\\models\\entities\\cargaCSV\\desastres_naturales_argentina.csv");
        System.out.println(this.hechoService.hechosDeUnArchivo("C:\\Users\\vicen\\Desktop\\wn\\facuCosas\\DDS\\Proyectos\\TPGrupal\\2025-tpa-ma-ma-grupo-23\\fuente-estatica\\src\\main\\java\\ar\\edu\\utn\\frba\\dds\\models\\entities\\cargaCSV\\desastres_naturales_argentina.csv"));
    }

    @DisplayName("Cambiar vigencia de un hecho")
    @Test
    public void cambiarVigenciaHecho(){
        this.archivoService.cargarArchivo("C:\\Users\\vicen\\Desktop\\wn\\facuCosas\\DDS\\Proyectos\\TPGrupal\\2025-tpa-ma-ma-grupo-23\\fuente-estatica\\src\\main\\java\\ar\\edu\\utn\\frba\\dds\\models\\entities\\cargaCSV\\desastres_naturales_argentina.csv");
        int tamanio1 = this.hechoService.obtenerHechos().size();
        this.hechoService.actualizarVigenciaHecho(1L);
        int tamanio2 = this.hechoService.obtenerHechos().size();
        Assertions.assertTrue(tamanio1 > tamanio2);
    }
}

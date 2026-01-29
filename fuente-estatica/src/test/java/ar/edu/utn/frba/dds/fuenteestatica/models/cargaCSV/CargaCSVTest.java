package ar.edu.utn.frba.dds.fuenteestatica.models.cargaCSV;

import ar.edu.utn.frba.dds.models.entities.cargaCSV.CargaCSV;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

class CargaCSVTest {
    private String path;

    @BeforeEach
    void init(){
        List<String> estructura = new ArrayList<>();

        String[] array = {"Título", "Descripción", "Categoría","Latitud", "Longitud", "Fecha del hecho"};
        estructura.addAll(Arrays.stream(array).toList());

        this.path = "src/main/java/ar/edu/utn/frba/dds/fuenteestatica/models/cargaCSV/desastres_naturales_argentina.csv";
    }


    @Test
    @DisplayName("Leer un archivo CSV y eliminar duplicados")
    public void lecturaCorrectaCSV() {
        this.path = "src/test/java/ar/edu/utn/frba/dds/fuenteestatica/models/cargaCSV/prueba_titulo_repetido.csv";

        String[] estructura = {"Título","Descripción","Categoría","Latitud","Longitud","Fecha del hecho"};

        List<Map<String,String>> hechos = CargaCSV.readDataLineByLine(this.path, estructura);

        String titulo1 = "Ráfagas de más de 100 km/h causa estragos en San Vicente, Misiones";
        String titulo2 = "Situación crítica por Precipitación de granizo en Chilecito, La Rioja";

        Assertions.assertEquals(titulo1, hechos.get(0).get("Título"));
        Assertions.assertEquals(titulo2, hechos.get(1).get("Título"));
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> {
            Map<String,String> hecho3 = hechos.get(2);
        });
    }

    @Test
    @DisplayName("Lectura CSV con columnas adicionales y desordenadas")
    public void lecturaColumnasDesordenadas() {
        this.path = "src/test/java/ar/edu/utn/frba/dds/fuenteestatica/models/cargaCSV/prueba_columnas_desordenadas.csv";

        String[] estructura = {"Título","Descripción","Categoría","Latitud","Longitud","Fecha del hecho"};

        List<Map<String,String>> hechos = CargaCSV.readDataLineByLine(this.path, estructura);

        String categoria1 = "Ráfagas de más de 100 km/h";
        String categoria2 = "Precipitación de granizo";

        Assertions.assertEquals(categoria1, hechos.get(0).get("Categoría"));
        Assertions.assertEquals(categoria2, hechos.get(1).get("Categoría"));
    }

    @Test
    @DisplayName("Lectura CSV con columnas faltantes")
    public void lecturaColumnasFaltantes() {
        this.path = "src/test/java/ar/edu/utn/frba/dds/fuenteestatica/models/cargaCSV/prueba_columnas_faltantes.csv";

        String[] estructura = {"Título","Descripción","Categoría","Latitud","Longitud","Fecha del hecho"};

        List<Map<String,String>> hechos = CargaCSV.readDataLineByLine(this.path, estructura);

        Assertions.assertEquals(new ArrayList<>(), hechos);
    }
}
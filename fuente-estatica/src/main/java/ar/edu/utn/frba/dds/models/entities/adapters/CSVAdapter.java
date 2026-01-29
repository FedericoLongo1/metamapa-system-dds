package ar.edu.utn.frba.dds.models.entities.adapters;

import ar.edu.utn.frba.dds.models.dto.input.HechoDTOInput;
import ar.edu.utn.frba.dds.models.entities.archivos.LeerArchivo;
import ar.edu.utn.frba.dds.models.entities.cargaCSV.CargaCSV;
import lombok.Builder;
import lombok.Setter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Builder
public class CSVAdapter implements LeerArchivo {
  @Setter
  public static List<String> estructura;

  /*
  public CSVAdapter(List<String> estructura){
    CSVAdapter.estructura = new ArrayList<>(estructura);
  }
  */


  public static List<HechoDTOInput> read(String path) {
    List<Map<String, String>> hechos = CargaCSV.readDataLineByLine(path, estructura.toArray(String[]::new));
    List<HechoDTOInput> hechosDTO = new ArrayList<>();

    for (Map<String, String> dato : hechos) {
      try {
        hechosDTO.add(toHechoFuenteEstaticaDTO(dato));
      } catch (Exception e) {
        System.err.println("Error al parsear línea: " + dato + " -> " + e.getMessage());
      }
    }
    return hechosDTO;
  }



  private static HechoDTOInput toHechoFuenteEstaticaDTO(Map<String, String> hecho){
    HechoDTOInput hechoFuenteEstaticaDTO = new HechoDTOInput();
    hechoFuenteEstaticaDTO.setTitulo(hecho.get("Título"));
    hechoFuenteEstaticaDTO.setDescripcion(hecho.get("Descripción"));
    hechoFuenteEstaticaDTO.setCategoria(hecho.get("Categoría"));
    hechoFuenteEstaticaDTO.setLatitud(Double.valueOf(hecho.get("Latitud")));
    hechoFuenteEstaticaDTO.setLongitud(Double.valueOf(hecho.get("Longitud")));
    hechoFuenteEstaticaDTO.setFecha(
        LocalDate.parse(hecho.get("Fecha del hecho"), DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    );
    return hechoFuenteEstaticaDTO;
  }
}

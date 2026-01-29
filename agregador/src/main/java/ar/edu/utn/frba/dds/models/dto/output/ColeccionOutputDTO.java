package ar.edu.utn.frba.dds.models.dto.output;

import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.entities.Info.Coleccion;
import ar.edu.utn.frba.dds.models.entities.Info.Criterio;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

@Data
@Builder
public class ColeccionOutputDTO {
  private String handle;
  private String titulo;
  private String descripcion;
  private List<CriterioColeccionOutputDTO> criteriosDePertenencia;
  private List<HechoDTO> hechos;
  private List<Long> fuentes;
  private String portada;
  private String nombreAlgoritmo;

  public static ColeccionOutputDTO of(Coleccion coleccion){

    List<CriterioColeccionOutputDTO> criteriosDTO = coleccion.getCriteriosDePertenencia().stream()
            .map(CriterioColeccionOutputDTO::of)
            .toList();

    return ColeccionOutputDTO.builder()
            .handle(coleccion.getHandle())
            .titulo(coleccion.getTitulo())
            .descripcion(coleccion.getDescripcion())
            .criteriosDePertenencia(criteriosDTO)
            .hechos(coleccion.getHechos().stream().map(HechoDTO::of).toList())
            .fuentes(coleccion.getFuentes().stream().map(Fuente::getId).toList())
            .portada(coleccion.getPath())
            .nombreAlgoritmo(coleccion.getConsenso().getTipo())
            .build();
  }
}
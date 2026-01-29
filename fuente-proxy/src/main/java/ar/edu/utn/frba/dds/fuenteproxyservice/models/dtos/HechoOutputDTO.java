package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos;

import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres.DDSiTPHechoDTO;
import ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.metamap.MetamapHechoDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class HechoOutputDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double latitud;
    private Double longitud;
    private LocalDateTime fechaDelAcontecimiento;
    private LocalDateTime fechaDeCarga;
    private LocalDateTime fechaDeModificacion;
    private String fuenteExterna;

    static public HechoOutputDTO metamapHechoToOutputDTO(MetamapHechoDTO metamapHechoDTO){
        return HechoOutputDTO.builder()
                .id(metamapHechoDTO.getId())
                .titulo(metamapHechoDTO.getTitulo())
                .descripcion(metamapHechoDTO.getDescripcion())
                .categoria(metamapHechoDTO.getCategoria())
                .fechaDelAcontecimiento(metamapHechoDTO.getFecha_acontecimiento().atStartOfDay())
                .fechaDeCarga(metamapHechoDTO.getFecha_reporte().atStartOfDay())
                .fechaDeModificacion(metamapHechoDTO.getFecha_modificacion())
                .latitud(metamapHechoDTO.getLugar().getLatitud())
                .longitud(metamapHechoDTO.getLugar().getLongitud())
                .build();
    }
    static public HechoOutputDTO ddsiTPHechoToOutputDTO(DDSiTPHechoDTO ddSiTPHechoDTO){
        return HechoOutputDTO.builder()
                .id(ddSiTPHechoDTO.getId())
                .titulo(ddSiTPHechoDTO.getTitulo())
                .descripcion(ddSiTPHechoDTO.getDescripcion())
                .categoria(ddSiTPHechoDTO.getCategoria())
                .fechaDelAcontecimiento(ddSiTPHechoDTO.getFecha_hecho())
                .fechaDeCarga(ddSiTPHechoDTO.getCreated_at())
                .latitud(ddSiTPHechoDTO.getLatitud())
                .longitud(ddSiTPHechoDTO.getLongitud())
                .fechaDeModificacion(ddSiTPHechoDTO.getUpdated_at())
                .build();
    }

}

package ar.edu.utn.frba.dds.fuenteproxyservice.models.dtos.external.desastres;

import lombok.Data;


import java.util.List;

@Data
public class DDSiTPServiceResponseDTO {
    private List<DDSiTPHechoDTO> data;
    private Integer last_page;
}

package ar.edu.utn.frba.dds.models.dto.input;

import ar.edu.utn.frba.dds.models.entities.Info.Categoria;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class CategoriaDTO {
    private String nombre;
    private Long id;
    public static CategoriaDTO of(Categoria categoria) {
        CategoriaDTO categoriaDTO = new CategoriaDTO();
        categoriaDTO.setNombre(categoria.getNombre());
        categoriaDTO.setId(categoria.getId());
        return categoriaDTO;
    }
}

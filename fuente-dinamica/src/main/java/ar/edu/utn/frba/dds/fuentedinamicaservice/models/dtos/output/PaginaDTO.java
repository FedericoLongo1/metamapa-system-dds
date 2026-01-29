package ar.edu.utn.frba.dds.fuentedinamicaservice.models.dtos.output;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;
import java.util.List;

@Getter
@Setter
public class PaginaDTO<T> {
    private List<T> content;
    private int number;
    private int size;
    private long totalElements;
    private int totalPages;

    public static <T> PaginaDTO<T> of(Page<T> page) {
        PaginaDTO<T> dto = new PaginaDTO<>();
        dto.setContent(page.getContent());
        dto.setNumber(page.getNumber());
        dto.setSize(page.getSize());
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        return dto;
    }
}

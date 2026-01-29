package ar.edu.utn.frba.dds.fuentedinamicaservice.dataInitializer;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Categoria;
import ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories.ICategoriaRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DatosIniciales {

    private final ICategoriaRepository categoriaRepository;

    public DatosIniciales(ICategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @PostConstruct
    public void cargarCategoriasIniciales() {
        List<Categoria> categorias = List.of(
                new Categoria("Naturaleza"),
                new Categoria("Tecnología"),
                new Categoria("Sociedad"),
                new Categoria("Cultura"),
                new Categoria("Otros")
                                            );
        categoriaRepository.saveAll(categorias);
        System.out.println("✅ Categorías iniciales cargadas");
    }
}
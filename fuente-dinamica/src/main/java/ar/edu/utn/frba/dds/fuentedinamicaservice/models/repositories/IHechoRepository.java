package ar.edu.utn.frba.dds.fuentedinamicaservice.models.repositories;

import ar.edu.utn.frba.dds.fuentedinamicaservice.models.entities.Info.Hecho;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Map;

@Repository
public interface IHechoRepository extends JpaRepository<Hecho, Long> {

    Page<Hecho> findByIdContribuyenteAndVigenteTrue(Long idContribuyente, Pageable pageable);

  /*
  public void save(Hecho hecho);

  public List<Hecho> obtenerHechos();

  public Hecho hechosPorID(Integer idH);

  public Map<Integer,Hecho> getHechos();
*/

}

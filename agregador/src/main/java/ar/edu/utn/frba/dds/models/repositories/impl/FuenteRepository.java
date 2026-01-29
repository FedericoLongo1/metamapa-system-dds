package ar.edu.utn.frba.dds.models.repositories.impl;


import ar.edu.utn.frba.dds.models.entities.Fuente.Fuente;
import ar.edu.utn.frba.dds.models.repositories.IFuenteRepository;
import java.util.ArrayList;
import java.util.HashMap;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class FuenteRepository {
    /*
    private HashMap<Integer, Fuente> fuentes = new HashMap<>();

    private Integer id = 1;
    @Override
    public List<Fuente> obtenerTodas() {
        return new ArrayList<>(fuentes.values());
    }

    @Override
    public List<Integer> obtenerIdsFuentes() {
        return new ArrayList<>(fuentes.keySet());
    }

    @Override
    public Fuente buscarFuente(Integer id){
        return fuentes.get(id);
    }

    @Override
    public void cargarFuente(Fuente fuente){
        fuentes.put(id, fuente);
        id++;
    }

     */
}

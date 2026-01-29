package ar.edu.utn.frba.dds.models.entities.cargaCSV;

import com.opencsv.CSVReader;

import java.io.FileReader;

import java.util.*;

public class CargaCSV {
    public static List<Map<String,String>> readDataLineByLine(String file, String[] parametros)
    {
        Map<String, Map<String, String>> mapaHechos = new LinkedHashMap<>();
        try {

            FileReader filereader = new FileReader(file);
            CSVReader csvReader = new CSVReader(filereader);
            String[] nextRecord;

            String[] primeraFila = csvReader.readNext();
            if (!verificarIntegridadColumnas(primeraFila, parametros)){
                throw new NullPointerException("Faltan columnas de datos en el archivo CSV");
            }

            Map<String,Integer> indicesParametros = obtenerIndicesParametros(primeraFila, parametros);

            while ((nextRecord = csvReader.readNext()) != null) {
                Map<String, String> record = new HashMap<>();

                for (String parametro : parametros) {
                    record.put(parametro, nextRecord[indicesParametros.get(parametro)]);
                }

                mapaHechos.put(record.get("Título"), record);
            }
        }
        catch (Exception e) {
            System.out.print(e.getMessage());
            return new ArrayList<>();
        }

        return new ArrayList<>(mapaHechos.values());
    }

    private static boolean verificarIntegridadColumnas(String[] columnas, String[] parametros){
        boolean integridad = true;
        for (String parametro : parametros){
            integridad = Arrays.asList(columnas).contains(parametro);
            if (!integridad){
                break;
            }
        }
        return integridad;
    }

    private static Map<String,Integer> obtenerIndicesParametros(String[] columnas, String[] parametros){
        Map<String,Integer> mapaIndices = new HashMap<>();

        for (String parametro : parametros){
            mapaIndices.put(parametro, obtenerIndiceParametro(columnas, parametro));
        }

        return mapaIndices;
    }

    private static Integer obtenerIndiceParametro(String[] columnas, String parametro){
        for (int i = 0; i < columnas.length; i++){
            if (parametro.equals(columnas[i])){
                return i;
            }
        }

        return -1;
    }
}



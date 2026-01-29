package ar.edu.utn.frba.dds.estadisticas.models;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class GeneradorDeZipsCSV {

  public static byte[] generarZipConCsv(Informe informe) throws Exception {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (ZipOutputStream zos = new ZipOutputStream(baos)) {

      // --- CSV 1: hechosPorProvinciaDeCadaColeccion ---
      ZipEntry entry1 = new ZipEntry("hechosPorProvinciaDeCadaColeccion.csv");
      zos.putNextEntry(entry1);

      // NO uses try-with-resources con PrintWriter aquí
      PrintWriter pw1 = new PrintWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
      pw1.println("Coleccion,Provincia,Cantidad");
      Map<String, Map<String,Integer>> hechosPorProvincia = informe.getHechosPorProvinciaDeCadaColeccion();
      if (hechosPorProvincia != null) {
        for (Map.Entry<String, Map<String,Integer>> e : hechosPorProvincia.entrySet()) {
          String coleccion = e.getKey();
          Map<String,Integer> provincias = e.getValue();
          if (provincias != null) {
            for (Map.Entry<String,Integer> sub : provincias.entrySet()) {
              pw1.println(csvEscape(coleccion) + "," + csvEscape(sub.getKey()) + "," + sub.getValue());
            }
          }
        }
      }
      pw1.flush(); // Solo flush, NO close
      zos.closeEntry();

      // --- CSV 2: categoriaConMasHechos ---
      ZipEntry entry2 = new ZipEntry("categoriaConMasHechos.csv");
      zos.putNextEntry(entry2);

      PrintWriter pw2 = new PrintWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
      pw2.println("Categoria,Cantidad");
      Map<String, Long> categoriaMasHechos = informe.getCategoriaConMasHechos();
      if (categoriaMasHechos != null) {
        for (Map.Entry<String, Long> e : categoriaMasHechos.entrySet()) {
          pw2.println(csvEscape(e.getKey()) + "," + e.getValue());
        }
      }
      pw2.flush();
      zos.closeEntry();

      // --- CSV 3: hechosPorProvinciaDeCadaCategoria ---
      ZipEntry entry3 = new ZipEntry("hechosPorProvinciaDeCadaCategoria.csv");
      zos.putNextEntry(entry3);

      PrintWriter pw3 = new PrintWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
      pw3.println("Categoria,Provincia,Cantidad");
      Map<String, Map<String,Integer>> hechosPorCategoria = informe.getHechosPorProvinciaDeCadaCategoria();
      if (hechosPorCategoria != null) {
        for (Map.Entry<String, Map<String,Integer>> e : hechosPorCategoria.entrySet()) {
          String categoria = e.getKey();
          Map<String,Integer> provincias = e.getValue();
          if (provincias != null) {
            for (Map.Entry<String,Integer> sub : provincias.entrySet()) {
              pw3.println(csvEscape(categoria) + "," + csvEscape(sub.getKey()) + "," + sub.getValue());
            }
          }
        }
      }
      pw3.flush();
      zos.closeEntry();

      // --- CSV 4: hechosPorHoraDeCadaCategoria ---
      ZipEntry entry4 = new ZipEntry("hechosPorHoraDeCadaCategoria.csv");
      zos.putNextEntry(entry4);

      PrintWriter pw4 = new PrintWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
      pw4.println("Categoria,Hora,Cantidad");
      Map<String, Map<Integer,Integer>> hechosPorHora = informe.getHechosPorHoraDeCadaCategoria();
      if (hechosPorHora != null) {
        for (Map.Entry<String, Map<Integer,Integer>> e : hechosPorHora.entrySet()) {
          String categoria = e.getKey();
          Map<Integer,Integer> horas = e.getValue();
          if (horas != null) {
            for (Map.Entry<Integer,Integer> sub : horas.entrySet()) {
              pw4.println(csvEscape(categoria) + "," + sub.getKey() + "," + sub.getValue());
            }
          }
        }
      }
      pw4.flush();
      zos.closeEntry();

      // --- CSV 5: cantidadDeSolicitudesSpam ---
      ZipEntry entry5 = new ZipEntry("cantidadDeSolicitudesSpam.csv");
      zos.putNextEntry(entry5);

      PrintWriter pw5 = new PrintWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
      pw5.println("Cantidad");
      Integer spam = informe.getCantidadDeSolicitudesSpam();
      pw5.println(spam != null ? spam : 0);
      pw5.flush();
      zos.closeEntry();

    } // Aquí se cierra automáticamente el ZipOutputStream

    return baos.toByteArray();
  }

  private static String csvEscape(String value) {
    if (value == null) return "";
    if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
      return "\"" + value.replace("\"", "\"\"") + "\"";
    }
    return value;
  }
}
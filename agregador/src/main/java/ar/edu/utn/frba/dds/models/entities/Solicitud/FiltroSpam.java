package ar.edu.utn.frba.dds.models.entities.Solicitud;

import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.regex.Pattern;

@Component
public class FiltroSpam {
    private static HashSet<String> palabras_filtro = new HashSet<>();
    private static HashSet<Pattern> regexs = new HashSet<>();

    static {
        palabras_filtro.add("gusta");
        palabras_filtro.add("odio");
        palabras_filtro.add("discrimina");
        palabras_filtro.add("feo");
        palabras_filtro.add("quitenlo");
        palabras_filtro.add("eliminenlo");
        palabras_filtro.add("mal");

        regexs.add(Pattern.compile("([a-zA-Z])\\1{5}"));
        regexs.add(Pattern.compile("(https?:|www\\.)?\\S+\\.(com|org|net|gov|edu|info|ar)"));
        regexs.add(Pattern.compile("\\s{5}"));
        regexs.add(Pattern.compile("(\\w+)(\\s+\\1){2}"));
    }


    public static boolean esSpam(String mensaje){
        String mensajeNormalizado = mensaje.toLowerCase();

        return mensajeNormalizado.length() < 50 ||
                palabras_filtro.stream().anyMatch(mensajeNormalizado::contains) ||
                regexs.stream().anyMatch(regex -> regex.matcher(mensajeNormalizado).find());
    }

    public static void evaluarSolicitud(SolicitudDeEliminacion solicitud){
        if (esSpam(solicitud.getMotivo().getContenido())){
            solicitud.cambiarEstado(Estados_Posibles.RECHAZADA, -100L);
        }
    }
}

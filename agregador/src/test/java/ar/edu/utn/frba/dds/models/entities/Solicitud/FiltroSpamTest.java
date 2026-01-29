package ar.edu.utn.frba.dds.models.entities.Solicitud;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class FiltroSpamTest {
    private FiltroSpam filtro;

    @BeforeEach
    void init(){
        filtro = new FiltroSpam();
    }

    @Test
    @DisplayName("Filtrar por spam de una letra")
    public void filtrarMensaje2(){
        Assertions.assertTrue(filtro.esSpam("noooooooooooooo me gustaaaaaaaaa esteeeeeeeeeee hechooooooooooooooo"));
    }

    @Test
    @DisplayName("Filtrar por espacios en blanco")
    public void filtrarMensaje3(){
        Assertions.assertTrue(filtro.esSpam("                                                                         "));
    }

    @Test
    @DisplayName("Filtrar por repetidos")
    public void filtrarMensaje4(){
        Assertions.assertTrue(filtro.esSpam("hola123 hola123 hola123 hola123 hola123 hola123 hola123 hola123"));
    }

    @Test
    @DisplayName("Filtrar por palabras filtro")
    public void filtrarMensaje5(){
        Assertions.assertTrue(filtro.esSpam("no, saquen este hecho porque discrimina a los arboles de madera vidrioPlatense"));
    }

    @Test
    @DisplayName("Mensaje valido")
    public void filtrarMensaje6(){
        Assertions.assertFalse(filtro.esSpam("Saquen este hecho porque hay menores de edad en la página y podrian ver esto"));
    }
}
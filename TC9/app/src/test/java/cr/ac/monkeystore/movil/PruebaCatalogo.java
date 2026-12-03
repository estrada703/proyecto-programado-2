package cr.ac.monkeystore.movil;

import static org.junit.Assert.assertEquals;

import org.json.JSONArray;
import org.junit.Test;

import java.util.List;

import cr.ac.monkeystore.movil.datos.remoto.ServicioCatalogo;
import cr.ac.monkeystore.movil.modelo.Franquicia;

public class PruebaCatalogo {
    @Test
    public void parseaElArregloDeFranquicias() throws Exception {
        List<Franquicia> l = ServicioCatalogo.parsear(new JSONArray(
                "[{\"id\":2,\"nombre\":\"Magic: The Gathering\",\"tipo\":\"Juego de cartas\",\"productos\":3,\"activa\":true}]"));
        assertEquals(1, l.size());
        assertEquals("Magic: The Gathering", l.get(0).getNombre());
        assertEquals(3, l.get(0).getProductos());
    }
}

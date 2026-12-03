package cr.ac.monkeystore.movil.datos.remoto;

import android.content.Context;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import cr.ac.monkeystore.movil.R;
import cr.ac.monkeystore.movil.modelo.Franquicia;
import cr.ac.monkeystore.movil.util.Bitacora;

/**
 * Pide el catálogo 1 a la Web API del PP1: GET http://10.0.2.2:5080/api/franquicias.
 * La dirección base y la ruta están en res/values/strings.xml.
 */
public class ServicioCatalogo {
    private final Context contexto;

    public ServicioCatalogo(Context contexto) {
        this.contexto = contexto.getApplicationContext();
    }

    /** URL completa del catálogo, armada con los recursos de texto. */
    public String url() {
        return contexto.getString(R.string.api_base_url) + contexto.getString(R.string.ruta_catalogo);
    }

    /**
     * Descarga el catálogo con un JsonArrayRequest.
     *
     * @param callback recibe la lista de franquicias o el error clasificado
     */
    public void obtener(final Callback<List<Franquicia>> callback) {
        JsonArrayRequest peticion = new JsonArrayRequest(Request.Method.GET, url(), null,
                respuesta -> {
                    try {
                        List<Franquicia> lista = parsear(respuesta);
                        Bitacora.i(Bitacora.TAG_LISTADO, "Catálogo recibido: " + lista.size() + " franquicias");
                        callback.alExito(lista);
                    } catch (JSONException e) {
                        Bitacora.e(Bitacora.TAG_LISTADO, "JSON del catálogo inválido", e);
                        callback.alError(new ErrorApi(ErrorApi.Tipo.RESPUESTA_INVALIDA));
                    }
                },
                error -> {
                    ErrorApi e = MapeadorErrores.desde(error);
                    Bitacora.w(Bitacora.TAG_LISTADO, "No se pudo cargar el catálogo: " + e.getTipo());
                    callback.alError(e);
                });
        peticion.setRetryPolicy(new DefaultRetryPolicy(8000, 1, 1.0f));
        ClienteVolley.cola(contexto).add(peticion);
    }

    /** Convierte el arreglo JSON [{ id, nombre, tipo, productos }] en objetos. */
    public static List<Franquicia> parsear(JSONArray arreglo) throws JSONException {
        List<Franquicia> lista = new ArrayList<>();
        for (int i = 0; i < arreglo.length(); i++) {
            JSONObject o = arreglo.getJSONObject(i);
            lista.add(new Franquicia(o.getInt("id"), o.getString("nombre"),
                    o.optString("tipo", ""), o.optInt("productos", 0)));
        }
        return lista;
    }
}

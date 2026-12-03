package cr.ac.monkeystore.movil.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

import cr.ac.monkeystore.movil.R;
import cr.ac.monkeystore.movil.datos.remoto.Callback;
import cr.ac.monkeystore.movil.datos.remoto.ErrorApi;
import cr.ac.monkeystore.movil.datos.remoto.ServicioCatalogo;
import cr.ac.monkeystore.movil.modelo.Franquicia;
import cr.ac.monkeystore.movil.util.Bordes;

/** TC9: botón «Cargar catálogo» que muestra las franquicias de la Web API en un ListView. */
public class CatalogoActivity extends AppCompatActivity {
    private final List<Franquicia> franquicias = new ArrayList<>();
    private ArrayAdapter<Franquicia> adaptador;
    private TextView tvMensaje;
    private View progreso;
    private Button btnCargar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);
        Bordes.aplicar(findViewById(android.R.id.content), true);

        tvMensaje = findViewById(R.id.tvMensaje);
        progreso = findViewById(R.id.progreso);
        btnCargar = findViewById(R.id.btnCargarCatalogo);
        ListView lista = findViewById(R.id.lvCatalogo);

        adaptador = new ArrayAdapter<Franquicia>(this, R.layout.item_franquicia, franquicias) {
            @NonNull
            @Override
            public View getView(int posicion, View vista, @NonNull ViewGroup padre) {
                View v = vista != null ? vista
                        : LayoutInflater.from(getContext()).inflate(R.layout.item_franquicia, padre, false);
                Franquicia f = getItem(posicion);
                ((TextView) v.findViewById(R.id.tvNombreFranquicia)).setText(f.getNombre());
                ((TextView) v.findViewById(R.id.tvDatoFranquicia)).setText(
                        getString(R.string.franquicia_detalle, f.getTipo(), f.getProductos()));
                return v;
            }
        };
        lista.setAdapter(adaptador);
        btnCargar.setOnClickListener(v -> cargar());
    }

    private void cargar() {
        progreso.setVisibility(View.VISIBLE);
        btnCargar.setEnabled(false);
        tvMensaje.setText("");
        new ServicioCatalogo(this).obtener(new Callback<List<Franquicia>>() {
            @Override
            public void alExito(List<Franquicia> resultado) {
                terminar();
                franquicias.clear();
                franquicias.addAll(resultado);
                adaptador.notifyDataSetChanged();
                tvMensaje.setTextColor(ContextCompat.getColor(CatalogoActivity.this, R.color.texto_secundario));
                tvMensaje.setText(resultado.isEmpty() ? getString(R.string.catalogo_vacio)
                        : getString(R.string.catalogo_conteo, resultado.size()));
            }

            @Override
            public void alError(ErrorApi error) {
                terminar();
                franquicias.clear();
                adaptador.notifyDataSetChanged();
                tvMensaje.setTextColor(ContextCompat.getColor(CatalogoActivity.this, R.color.estado_rojo));
                tvMensaje.setText(R.string.error_catalogo); // la app sigue abierta
            }
        });
    }

    private void terminar() {
        progreso.setVisibility(View.INVISIBLE);
        btnCargar.setEnabled(true);
    }
}

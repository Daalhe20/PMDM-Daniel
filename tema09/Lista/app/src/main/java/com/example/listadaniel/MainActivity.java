package com.example.listadaniel;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.progressindicator.CircularProgressIndicator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String URL_LISTAR = "http://10.0.2.2/api/listar.php";
    private final ArrayList<Pokemon> pokemons = new ArrayList<>();
    private AdaptadorPokemon adaptadorPokemon;
    private RequestQueue cola;
    private CircularProgressIndicator indicadorCircular;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        RecyclerView rvLista = findViewById(R.id.rvLista);
        rvLista.setLayoutManager(new LinearLayoutManager(this));
        rvLista.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adaptadorPokemon = new AdaptadorPokemon(pokemons);
        rvLista.setAdapter(adaptadorPokemon);

        cola = Volley.newRequestQueue(this);
        indicadorCircular = findViewById(R.id.indicadorCircular);
        cargarPokemons();
    }

    private void cargarPokemons() {
        JsonArrayRequest peticion = new JsonArrayRequest(
                Request.Method.GET, URL_LISTAR, null,
                respuesta -> {
                    indicadorCircular.setVisibility(View.GONE);
                    rellenarLista(respuesta);
                },
                error -> {
                    indicadorCircular.setVisibility(View.GONE);
                    Log.e(TAG, "Error al pedir " + URL_LISTAR, error);
                    Toast.makeText(this, R.string.error_connect, Toast.LENGTH_LONG).show();
                });
        indicadorCircular.setVisibility(View.VISIBLE);
        cola.add(peticion);
    }

    private void rellenarLista(JSONArray array) {
        pokemons.clear();
        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject objeto = array.getJSONObject(i);
                pokemons.add(new Pokemon(
                        objeto.getInt("id"),
                        objeto.getString("titulo"),
                        objeto.getString("anio"),
                        objeto.getString("imagen")));
            }
        } catch (JSONException e) {
            Log.e(TAG, "JSON inesperado " + URL_LISTAR, e);
            Toast.makeText(this, R.string.error_json, Toast.LENGTH_LONG).show();
        }
        adaptadorPokemon.notifyDataSetChanged();
    }
}
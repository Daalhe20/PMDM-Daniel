package com.example.listadaniel;

import static android.content.ContentValues.TAG;
import static android.view.View.GONE;

import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONException;

public class DetalleActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int id = getIntent().getIntExtra(EXTRA_ID, -1);
        String url = Uri.parse("http://10.0.2.2/api/ver.php").buildUpon()
                .appendQueryParameter("id", String.valueOf(id))
                .build().toString();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageView ivImagen = findViewById(R.id.imagenPokemon);
        TextView tvTitulo = findViewById(R.id.tvTitulo);
        TextView tvAnio = findViewById(R.id.tvSubtitulo);
        TextView tvMensajeError = findViewById(R.id.tvMensajeError);

        RequestQueue cola = Volley.newRequestQueue(this);
        JsonObjectRequest peticion = new JsonObjectRequest(Request.Method.GET, url, null,
                pokemon -> {
                    try {
                        String titulo = pokemon.getString("titulo");
                        tvTitulo.setText(titulo);
                        tvAnio.setText(pokemon.getString("anio"));
                        Glide.with(this).load(pokemon.getString("imagen")).into(ivImagen);
                        getSupportActionBar().setTitle(titulo);
                    } catch (JSONException e) {
                        Log.e(TAG, "JSON inesperado", e);
                    }
                },
                error -> {
                    tvTitulo.setVisibility(GONE);
                    tvAnio.setVisibility(GONE);
                    tvMensajeError.setVisibility(View.VISIBLE);
                    if (error.networkResponse != null && error.networkResponse.statusCode == 404) {
                        tvMensajeError.setText(R.string.error_404);
                    } else {
                        tvMensajeError.setText(R.string.error_connect);
                    }
                });
        cola.add(peticion);
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
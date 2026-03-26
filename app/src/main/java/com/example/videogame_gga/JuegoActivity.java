package com.example.videogame_gga;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

public class JuegoActivity extends AppCompatActivity {

    private PantallaJuego pantallaJuego_GGA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String nombre_GGA = getIntent().getStringExtra("NOMBRE");
        int nivel_GGA = getIntent().getIntExtra("NIVEL", 1);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        pantallaJuego_GGA = new PantallaJuego(this, nombre_GGA, nivel_GGA);
        setContentView(pantallaJuego_GGA);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        pantallaJuego_GGA.detenerJuego_GGA();
    }
}
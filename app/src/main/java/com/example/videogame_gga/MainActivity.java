package com.example.videogame_gga;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    private EditText etNombre_GGA;
    private RadioGroup rgDificultad_GGA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombre_GGA = findViewById(R.id.etNombre_GGA);
        rgDificultad_GGA = findViewById(R.id.rgDificultad_GGA);

        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                findViewById(android.R.id.content).invalidate();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (etNombre_GGA != null) {
            etNombre_GGA.setEnabled(true);
            etNombre_GGA.setFocusableInTouchMode(true);
        }
        getWindow().getDecorView().post(new Runnable() {
            @Override
            public void run() {
                findViewById(android.R.id.content).invalidate();
            }
        });
    }

    public void iniciarJuego_GGA(View view) {
        String nombrePiloto_GGA = etNombre_GGA.getText().toString();

        if (nombrePiloto_GGA.isEmpty()) {
            Toast.makeText(this, "Introduce un nombre", Toast.LENGTH_SHORT).show();
            return;
        }

        int nivel_GGA = 1;
        if (rgDificultad_GGA.getCheckedRadioButtonId() == R.id.rbNivel2_GGA) {
            nivel_GGA = 2;
        }

        Intent intent_GGA = new Intent(this, JuegoActivity.class);
        intent_GGA.putExtra("NOMBRE", nombrePiloto_GGA);
        intent_GGA.putExtra("NIVEL", nivel_GGA);
        startActivity(intent_GGA);
    }
}
package com.example.videogame_gga;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.RectF;

public class Nave {

    public float x_GGA, y_GGA;
    public float velocidad_GGA;
    public int ancho_GGA = 150;
    public int alto_GGA = 150;
    private Bitmap imagen_GGA;

    public Nave(float x, float y, float velocidad, Bitmap imagen) {
        this.x_GGA = x;
        this.y_GGA = y;
        this.velocidad_GGA = velocidad;
        this.imagen_GGA = imagen;
    }

    public void moverDerecha_GGA() {
        x_GGA += velocidad_GGA;
    }

    public RectF getHitbox_GGA() {
        return new RectF(x_GGA, y_GGA, x_GGA + ancho_GGA, y_GGA + alto_GGA);
    }

    public void dibujar_GGA(Canvas canvas) {
        canvas.drawBitmap(imagen_GGA, null, getHitbox_GGA(), null);
    }
}
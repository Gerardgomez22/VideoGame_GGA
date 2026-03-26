package com.example.videogame_gga;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.media.MediaPlayer;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import java.util.ArrayList;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

@SuppressLint("ViewConstructor")
public class PantallaJuego extends View {

    private String nombre_GGA;
    private int nivel_GGA;
    private int ancho_GGA = 0, alto_GGA = 0;
    private float miNaveY_GGA, miNaveX_GGA, targetY_GGA;
    private boolean gameOver_GGA = false;
    private boolean inicializado_GGA = false;
    private float dificultadVelocidad_GGA = 5f;
    private int frames_GGA = 0;
    private int puntos_GGA = 0;
    private float velocidadNave_GGA = 12f;
    private boolean dobleDisparo_GGA = false;
    private int fireRate_GGA = 25;
    private boolean tieneEscudo_GGA = false;
    private RectF btnReiniciar_GGA, btnMenu_GGA;
    private RectF miHitbox_GGA = new RectF();
    private RectF visualNave_GGA = new RectF();
    private Bitmap imgMiNave_GGA;
    private Bitmap imgEnemigo_GGA;
    private MediaPlayer gameloop_GGA;
    private MediaPlayer choque_GGA;
    private Timer timer_GGA;
    private Handler handler_GGA = new Handler();
    private Random random_GGA = new Random();
    private ArrayList<Nave> enemigos_GGA = new ArrayList<>();
    private ArrayList<RectF> misDisparos_GGA = new ArrayList<>();
    private ArrayList<RectF> disparosEnemigos_GGA = new ArrayList<>();
    private float[] estrellasX_GGA = new float[100];
    private float[] estrellasY_GGA = new float[100];
    private ArrayList<float[]> explosiones_GGA = new ArrayList<>();
    private Paint pEstrellas_GGA, pTexto_GGA, pExp_GGA, pMejora_GGA, pTextoMej_GGA;
    private Paint pDisparoMio_GGA, pDisparoEnem_GGA, pBoton_GGA, pEscudo_GGA;

    class Mejora_GGA {
        RectF hitbox;
        int tipo;
        public Mejora_GGA(float x, float y, int tipo) {
            hitbox = new RectF(x, y, x + 60, y + 60);
            this.tipo = tipo;
        }
    }
    private ArrayList<Mejora_GGA> mejoras_GGA = new ArrayList<>();

    public PantallaJuego(Context context, String nombre, int nivel) {
        super(context);
        this.nombre_GGA = nombre;
        this.nivel_GGA = nivel;
        this.setFocusable(true);
        this.setFocusableInTouchMode(true);

        Bitmap bmpNaveOriginal = BitmapFactory.decodeResource(getResources(), R.drawable.mi_nave);
        if (bmpNaveOriginal != null) imgMiNave_GGA = Bitmap.createScaledBitmap(bmpNaveOriginal, 150, 150, true);
        Bitmap bmpEnemigoOriginal = BitmapFactory.decodeResource(getResources(), R.drawable.nave_enemiga);
        if (bmpEnemigoOriginal != null) imgEnemigo_GGA = Bitmap.createScaledBitmap(bmpEnemigoOriginal, 150, 150, true);

        try {
            gameloop_GGA = MediaPlayer.create(context, R.raw.musica_fondo);
            choque_GGA = MediaPlayer.create(context, R.raw.explosion);
            if (gameloop_GGA != null) gameloop_GGA.setLooping(true);
        } catch (Exception e) {}

        inicializarPinceles_GGA();

        this.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                getViewTreeObserver().removeOnGlobalLayoutListener(this);
                ancho_GGA = getWidth();
                alto_GGA = getHeight();
                if (ancho_GGA > 0 && alto_GGA > 0) {
                    miNaveX_GGA = ancho_GGA - 200;
                    miNaveY_GGA = alto_GGA / 2f;
                    targetY_GGA = miNaveY_GGA;
                    btnReiniciar_GGA = new RectF(ancho_GGA / 2f - 250, alto_GGA / 2f + 100, ancho_GGA / 2f - 10, alto_GGA / 2f + 200);
                    btnMenu_GGA = new RectF(ancho_GGA / 2f + 10, alto_GGA / 2f + 100, ancho_GGA / 2f + 250, alto_GGA / 2f + 200);
                    for (int i = 0; i < 100; i++) {
                        estrellasX_GGA[i] = random_GGA.nextInt(ancho_GGA);
                        estrellasY_GGA[i] = random_GGA.nextInt(alto_GGA);
                    }
                    inicializado_GGA = true;
                    iniciarBucle_GGA();
                }
            }
        });
    }

    private void inicializarPinceles_GGA() {
        pEstrellas_GGA = new Paint(); pEstrellas_GGA.setColor(Color.WHITE);
        pTexto_GGA = new Paint(); pTexto_GGA.setColor(Color.WHITE); pTexto_GGA.setTextSize(60);
        pExp_GGA = new Paint(); pExp_GGA.setColor(Color.parseColor("#FFA500"));
        pMejora_GGA = new Paint(); pMejora_GGA.setColor(Color.GREEN);
        pTextoMej_GGA = new Paint(); pTextoMej_GGA.setColor(Color.BLACK); pTextoMej_GGA.setTextSize(40);
        pDisparoMio_GGA = new Paint(); pDisparoMio_GGA.setColor(Color.CYAN);
        pDisparoEnem_GGA = new Paint(); pDisparoEnem_GGA.setColor(Color.RED);
        pBoton_GGA = new Paint(); pBoton_GGA.setColor(Color.DKGRAY);
        pEscudo_GGA = new Paint(); pEscudo_GGA.setColor(Color.CYAN); pEscudo_GGA.setStyle(Paint.Style.STROKE); pEscudo_GGA.setStrokeWidth(5);
    }

    public void iniciarBucle_GGA() {
        gameOver_GGA = false;
        puntos_GGA = 0;
        frames_GGA = 0;
        dificultadVelocidad_GGA = 5f;
        velocidadNave_GGA = 12f;
        dobleDisparo_GGA = false;
        fireRate_GGA = 25;
        tieneEscudo_GGA = false;
        enemigos_GGA.clear();
        misDisparos_GGA.clear();
        disparosEnemigos_GGA.clear();
        mejoras_GGA.clear();
        explosiones_GGA.clear();
        if (gameloop_GGA != null) {
            try { gameloop_GGA.seekTo(0); gameloop_GGA.start(); } catch (Exception e) {}
        }
        if (timer_GGA != null) timer_GGA.cancel();
        timer_GGA = new Timer();
        timer_GGA.schedule(new TimerTask() {
            @Override
            public void run() {
                handler_GGA.post(new Runnable() {
                    @Override
                    public void run() {
                        if (!gameOver_GGA && inicializado_GGA) {
                            actualizarLogica_GGA();
                            invalidate();
                        }
                    }
                });
            }
        }, 0, 20);
    }

    private void generarEnemigo_GGA() {
        if (alto_GGA <= 0) return;
        float y = random_GGA.nextInt(Math.max(1, alto_GGA - 150));
        float x = -random_GGA.nextInt(1000) - 200;
        enemigos_GGA.add(new Nave(x, y, dificultadVelocidad_GGA, imgEnemigo_GGA));
    }

    private void aplicarMejora_GGA(int tipo) {
        switch(tipo) {
            case 0: dobleDisparo_GGA = true; break;
            case 1: fireRate_GGA = 10; break;
            case 2: tieneEscudo_GGA = true; break;
            case 3: velocidadNave_GGA = 25f; break;
        }
    }

    private void actualizarLogica_GGA() {
        if (enemigos_GGA.size() < (nivel_GGA == 1 ? 3 : 6)) generarEnemigo_GGA();
        frames_GGA++;
        int nuevosEnemigos_GGA = 0;
        if (Math.abs(miNaveY_GGA - targetY_GGA) > velocidadNave_GGA) {
            if (miNaveY_GGA < targetY_GGA) miNaveY_GGA += velocidadNave_GGA;
            else miNaveY_GGA -= velocidadNave_GGA;
        } else {
            miNaveY_GGA = targetY_GGA;
        }
        miHitbox_GGA.set(miNaveX_GGA + 40, miNaveY_GGA + 40, miNaveX_GGA + 110, miNaveY_GGA + 110);
        visualNave_GGA.set(miNaveX_GGA, miNaveY_GGA, miNaveX_GGA + 150, miNaveY_GGA + 150);
        if (frames_GGA % 100 == 0) {
            dificultadVelocidad_GGA += 0.5f;
            for (Nave n : enemigos_GGA) n.velocidad_GGA = dificultadVelocidad_GGA;
        }
        if (frames_GGA % fireRate_GGA == 0) {
            if (dobleDisparo_GGA) {
                misDisparos_GGA.add(new RectF(miNaveX_GGA - 40, miNaveY_GGA + 20, miNaveX_GGA, miNaveY_GGA + 40));
                misDisparos_GGA.add(new RectF(miNaveX_GGA - 40, miNaveY_GGA + 110, miNaveX_GGA, miNaveY_GGA + 130));
            } else {
                misDisparos_GGA.add(new RectF(miNaveX_GGA - 40, miNaveY_GGA + 65, miNaveX_GGA, miNaveY_GGA + 85));
            }
        }
        if (frames_GGA % 350 == 0) {
            mejoras_GGA.add(new Mejora_GGA(-100, random_GGA.nextInt(Math.max(1, alto_GGA - 100)), random_GGA.nextInt(4)));
        }
        for (int i = 0; i < 100; i++) {
            estrellasX_GGA[i] -= 2;
            if (estrellasX_GGA[i] < 0) { estrellasX_GGA[i] = ancho_GGA; estrellasY_GGA[i] = random_GGA.nextInt(alto_GGA); }
        }
        for (int i = explosiones_GGA.size() - 1; i >= 0; i--) {
            float[] exp = explosiones_GGA.get(i);
            exp[2] += 4f;
            if (exp[2] > 80f) explosiones_GGA.remove(i);
        }
        for (int i = mejoras_GGA.size() - 1; i >= 0; i--) {
            Mejora_GGA mej = mejoras_GGA.get(i);
            mej.hitbox.offset(8, 0);
            if (RectF.intersects(miHitbox_GGA, mej.hitbox)) { aplicarMejora_GGA(mej.tipo); mejoras_GGA.remove(i); }
            else if (mej.hitbox.left > ancho_GGA) { mejoras_GGA.remove(i); }
        }
        for (int i = enemigos_GGA.size() - 1; i >= 0; i--) {
            Nave enemigo = enemigos_GGA.get(i);
            enemigo.moverDerecha_GGA();
            if (RectF.intersects(miHitbox_GGA, enemigo.getHitbox_GGA())) {
                if (tieneEscudo_GGA) {
                    tieneEscudo_GGA = false;
                    explosiones_GGA.add(new float[]{enemigo.x_GGA + 75, enemigo.y_GGA + 75, 10f});
                    reproducirExplosion_GGA();
                    enemigos_GGA.remove(i); nuevosEnemigos_GGA++; continue;
                } else { activarGameOver_GGA(); return; }
            }
            if (enemigo.x_GGA > ancho_GGA) { enemigos_GGA.remove(i); nuevosEnemigos_GGA++; }
            else if (nivel_GGA == 2 && random_GGA.nextInt(150) == 1) {
                disparosEnemigos_GGA.add(new RectF(enemigo.x_GGA + enemigo.ancho_GGA, enemigo.y_GGA + (enemigo.alto_GGA / 2f) - 10, enemigo.x_GGA + enemigo.ancho_GGA + 40, enemigo.y_GGA + (enemigo.alto_GGA / 2f) + 10));
            }
        }
        for (int i = misDisparos_GGA.size() - 1; i >= 0; i--) {
            RectF disparo = misDisparos_GGA.get(i);
            disparo.offset(-25, 0);
            boolean impactado_GGA = false;
            for (int j = enemigos_GGA.size() - 1; j >= 0; j--) {
                Nave enem = enemigos_GGA.get(j);
                if (RectF.intersects(disparo, enem.getHitbox_GGA())) {
                    reproducirExplosion_GGA();
                    explosiones_GGA.add(new float[]{enem.x_GGA + 75, enem.y_GGA + 75, 10f});
                    enemigos_GGA.remove(j); nuevosEnemigos_GGA++; impactado_GGA = true;
                    puntos_GGA += 100;
                    break;
                }
            }
            if (impactado_GGA || disparo.right < 0) misDisparos_GGA.remove(i);
        }
        for (int i = disparosEnemigos_GGA.size() - 1; i >= 0; i--) {
            RectF disparo = disparosEnemigos_GGA.get(i);
            disparo.offset(15, 0);
            if (RectF.intersects(miHitbox_GGA, disparo)) {
                if (tieneEscudo_GGA) { tieneEscudo_GGA = false; disparosEnemigos_GGA.remove(i); }
                else { activarGameOver_GGA(); return; }
            } else if (disparo.left > ancho_GGA) { disparosEnemigos_GGA.remove(i); }
        }
        for (int i = 0; i < nuevosEnemigos_GGA; i++) generarEnemigo_GGA();
    }

    private void reproducirExplosion_GGA() {
        try {
            if (choque_GGA != null) {
                choque_GGA.seekTo(0);
                choque_GGA.start();
            }
        } catch (Exception e) {}
    }

    private void activarGameOver_GGA() {
        gameOver_GGA = true;
        if (timer_GGA != null) timer_GGA.cancel();
        try {
            if (gameloop_GGA != null && gameloop_GGA.isPlaying()) gameloop_GGA.stop();
            reproducirExplosion_GGA();
        } catch (Exception e) {}
        invalidate();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        if (gameOver_GGA && event.getAction() == MotionEvent.ACTION_DOWN) {
            if (btnReiniciar_GGA != null && btnReiniciar_GGA.contains(x, y)) { iniciarBucle_GGA(); }
            else if (btnMenu_GGA != null && btnMenu_GGA.contains(x, y)) {
                detenerJuego_GGA();
                Context context = getContext();
                Intent intent = new Intent(context, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                if (context instanceof Activity) ((Activity) context).finish();
            }
            return true;
        }
        if (!gameOver_GGA && (event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_DOWN)) {
            targetY_GGA = y - 75;
        }
        return true;
    }

    @Override
    public boolean onKeyDown(int keyCode, android.view.KeyEvent event) {
        if (gameOver_GGA) return super.onKeyDown(keyCode, event);
        if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_UP) { targetY_GGA -= 100; return true; }
        else if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN) { targetY_GGA += 100; return true; }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (!inicializado_GGA) return;
        canvas.drawColor(Color.BLACK);
        for (int i = 0; i < 100; i++) canvas.drawCircle(estrellasX_GGA[i], estrellasY_GGA[i], 3, pEstrellas_GGA);

        pTexto_GGA.setTextSize(60);
        pTexto_GGA.setColor(Color.WHITE);
        canvas.drawText("Piloto: " + nombre_GGA, 50, 80, pTexto_GGA);
        canvas.drawText("Puntos: " + puntos_GGA, ancho_GGA - 400, 80, pTexto_GGA);

        for (float[] exp : explosiones_GGA) canvas.drawCircle(exp[0], exp[1], exp[2], pExp_GGA);
        for (Mejora_GGA m : mejoras_GGA) {
            canvas.drawRect(m.hitbox, pMejora_GGA);
            String letra = (m.tipo == 0) ? "D" : (m.tipo == 1) ? "R" : (m.tipo == 2) ? "E" : "V";
            canvas.drawText(letra, m.hitbox.left + 15, m.hitbox.bottom - 15, pTextoMej_GGA);
        }
        for (RectF d : misDisparos_GGA) canvas.drawRect(d, pDisparoMio_GGA);
        for (RectF d : disparosEnemigos_GGA) canvas.drawRect(d, pDisparoEnem_GGA);
        for (Nave e : enemigos_GGA) e.dibujar_GGA(canvas);
        if (imgMiNave_GGA != null) canvas.drawBitmap(imgMiNave_GGA, null, visualNave_GGA, null);
        if (tieneEscudo_GGA) canvas.drawCircle(visualNave_GGA.centerX(), visualNave_GGA.centerY(), 90, pEscudo_GGA);

        if (gameOver_GGA) {
            pTexto_GGA.setColor(Color.RED); pTexto_GGA.setTextSize(120);
            canvas.drawText("GAME OVER", ancho_GGA / 3f, alto_GGA / 2f - 100, pTexto_GGA);
            pTexto_GGA.setColor(Color.WHITE); pTexto_GGA.setTextSize(60);
            canvas.drawText("PUNTOS TOTALES: " + puntos_GGA, ancho_GGA / 3f, alto_GGA / 2f, pTexto_GGA);

            canvas.drawRect(btnReiniciar_GGA, pBoton_GGA);
            canvas.drawRect(btnMenu_GGA, pBoton_GGA);
            pTexto_GGA.setTextSize(40);
            canvas.drawText("REINICIAR", btnReiniciar_GGA.left + 20, btnReiniciar_GGA.centerY() + 15, pTexto_GGA);
            canvas.drawText("MENU", btnMenu_GGA.left + 60, btnMenu_GGA.centerY() + 15, pTexto_GGA);
        }
    }

    public void pausarJuego_GGA() {
        if (timer_GGA != null) timer_GGA.cancel();
        try { if (gameloop_GGA != null && gameloop_GGA.isPlaying()) gameloop_GGA.pause(); } catch (Exception e) {}
    }

    public void reanudarJuego_GGA() {
        if (!gameOver_GGA && inicializado_GGA) iniciarBucle_GGA();
    }

    public void detenerJuego_GGA() {
        if (timer_GGA != null) timer_GGA.cancel();
        try {
            if (gameloop_GGA != null) {
                if (gameloop_GGA.isPlaying()) gameloop_GGA.stop();
                gameloop_GGA.release(); gameloop_GGA = null;
            }
            if (choque_GGA != null) {
                if (choque_GGA.isPlaying()) choque_GGA.stop();
                choque_GGA.release(); choque_GGA = null;
            }
        } catch (Exception e) {}
    }
}
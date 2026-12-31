package io.github.package_game_survival.desastres;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.GraficosProcedurales;

/** Anillo expansivo esquivable con i-frames. */
public class OndaSismica implements Pool.Poolable {

    private static final int DANIO = 12;
    private float x, y, radio, radioMax, vel;
    private boolean golpea;

    public void init(float x, float y, float radioMax, float vel) {
        this.x = x;
        this.y = y;
        this.radio = 8f;
        this.radioMax = radioMax;
        this.vel = vel;
        this.golpea = true;
    }

    public boolean update(float delta, IMundoJuego mundo) {
        radio += vel * delta;
        Jugador j = mundo.getJugador();
        if (golpea && j != null && !j.isMuerto() && !j.tieneIFramesDash() && !j.estaHaciendoDash()) {
            float d = Vector2.dst(x, y, j.getCentroX(), j.getY());
            if (Math.abs(d - radio) <= 14f) {
                j.recibirAtaque(null, DANIO);
                golpea = false;
            }
        }
        return radio < radioMax;
    }

    public void draw(Batch b) {
        float a = 1f - radio / radioMax;
        GraficosProcedurales.forma(b, GraficosProcedurales.anillo(), x, y, radio, 0.85f, 0.7f, 0.3f, 0.55f * a);
        b.setColor(Color.WHITE);
    }

    @Override public void reset() { golpea = true; }
}

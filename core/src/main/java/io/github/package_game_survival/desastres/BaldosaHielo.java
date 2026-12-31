package io.github.package_game_survival.desastres;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

/** Zona de hielo que ralentiza al jugador. */
public class BaldosaHielo implements Pool.Poolable {

    private float x, y, radio, restante, slow;
    private TextureRegion textura;

    public void init(float x, float y, float radio, float duracion, float slow) {
        this.x = x;
        this.y = y;
        this.radio = radio;
        this.restante = duracion;
        this.slow = slow;
        this.textura = Assets.getRegionOpcional(PathManager.BALDOSA_HIELO_TEXTURE);
    }

    public boolean update(float delta, IMundoJuego mundo) {
        restante -= delta;
        Jugador j = mundo.getJugador();
        if (j != null && Vector2.dst2(x, y, j.getCentroX(), j.getY()) <= radio * radio) {
            j.aplicarSlowTerreno(slow);
        }
        return restante > 0f;
    }

    public void draw(Batch b) {
        float a = Math.min(1f, restante / 0.6f);
        if (textura != null) {
            b.setColor(1f, 1f, 1f, 0.7f * a);
            b.draw(textura, x - radio, y - radio, radio * 2f, radio * 2f);
        } else {
            GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), x, y, radio, 0.55f, 0.85f, 1f, 0.35f * a);
            GraficosProcedurales.forma(b, GraficosProcedurales.anillo(), x, y, radio, 0.75f, 0.95f, 1f, 0.7f * a);
        }
        b.setColor(Color.WHITE);
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getRadio() { return radio; }

    @Override public void reset() { restante = 0f; textura = null; }
}

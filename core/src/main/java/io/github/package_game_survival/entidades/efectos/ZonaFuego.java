package io.github.package_game_survival.entidades.efectos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.seres.enemigos.Enemigo;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

/** Zona de fuego aliada: quema enemigos y da calor al jugador. */
public class ZonaFuego implements Pool.Poolable {

    private static final float INTERVALO = 0.5f;
    private static final float RADIO_CALOR_EXTRA = 50f;

    private float x, y, radio, restante, duracion, tick;
    private int danio;
    private TextureRegion textura;

    public void init(float x, float y, float radio, float duracion, int danio) {
        this.x = x; this.y = y; this.radio = radio;
        this.duracion = this.restante = duracion;
        this.danio = danio;
        this.tick = 0.1f;
        this.textura = Assets.getRegionOpcional(PathManager.ZONA_FUEGO_TEXTURE);
    }

    public boolean update(float delta, IMundoJuego mundo) {
        restante -= delta;
        Jugador j = mundo.getJugador();
        float rc = radio + RADIO_CALOR_EXTRA;
        if (j != null && Vector2.dst2(x, y, j.getCentroX(), j.getY()) < rc * rc) j.setSintiendoCalor(true);

        tick -= delta;
        if (tick <= 0f) {
            tick = INTERVALO;
            Array<Enemigo> enemigos = mundo.getEnemigos();
            for (int i = enemigos.size - 1; i >= 0; i--) {
                if (i >= enemigos.size) continue;
                Enemigo e = enemigos.get(i);
                float alcance = radio + 8f;
                if (Vector2.dst2(x, y, e.getCentroX(), e.getY() + 6f) < alcance * alcance) {
                    e.recibirAtaqueDeJugador(danio, TextoFlotante.Tipo.DANIO);
                }
            }
        }
        return restante > 0f;
    }

    public float getIntensidad() { return MathUtils.clamp(restante / 0.6f, 0f, 1f); }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getRadio() { return radio; }

    public void draw(Batch b) {
        float a = getIntensidad();
        float t = duracion - restante;
        if (textura != null) {
            b.setColor(1f, 1f, 1f, a);
            b.draw(textura, x - radio, y - radio, radio * 2f, radio * 2f);
        } else {
            GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), x, y, radio * 1.5f, 1f, 0.4f, 0.1f, 0.7f * a);
            GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), x, y, radio, 1f, 0.35f, 0.05f, 0.3f * a);
            for (int i = 0; i < 4; i++) {
                float ang = i * 1.57f + x;
                float fx = x + MathUtils.cos(ang) * radio * 0.5f;
                float fy = y + MathUtils.sin(ang) * radio * 0.5f + MathUtils.sin(t * 12f + i) * 2f;
                GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), fx, fy, radio * 0.28f, 1f, 0.6f, 0.15f, 0.7f * a);
                GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), fx, fy, radio * 0.13f, 1f, 0.9f, 0.5f, 0.9f * a);
            }
        }
        b.setColor(Color.WHITE);
    }

    @Override public void reset() { restante = 0f; }
}

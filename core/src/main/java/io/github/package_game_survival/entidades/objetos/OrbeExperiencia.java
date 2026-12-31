package io.github.package_game_survival.entidades.objetos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.entidades.seres.jugadores.Jugador;
import io.github.package_game_survival.managers.Assets;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;
import io.github.package_game_survival.managers.PathManager;

/** Orbe de Esencia Lunar. */
public class OrbeExperiencia implements Pool.Poolable {

    public static final float RADIO_IMAN = 115f;
    private static final float DURACION_MAXIMA = 60f;

    private final Vector2 pos = new Vector2();
    private final Vector2 vel = new Vector2();
    private int valor;
    private float tiempo, atraccion;
    private boolean atraido, dorado;
    private TextureRegion textura;

    public void init(float x, float y, int valor) {
        pos.set(x, y);
        vel.setToRandomDirection().scl(MathUtils.random(40f, 90f));
        this.valor = valor;
        tiempo = 0f;
        atraccion = 0f;
        atraido = false;
        dorado = MathUtils.randomBoolean(0.35f);
        textura = Assets.getRegionOpcional(PathManager.ORBE_XP_TEXTURE);
    }

    public boolean update(float delta, Jugador j) {
        tiempo += delta;
        if (j == null || j.isMuerto()) return tiempo < DURACION_MAXIMA;

        float dx = j.getCentroX() - pos.x, dy = j.getPuntoDebilY() - pos.y;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        float radioIman = j.getRadioIman();
        if (!atraido && tiempo > 0.35f && dist < radioIman) atraido = true;

        if (atraido) {
            if (dist < 10f) {
                j.ganarExperiencia(valor);
                AudioManager.getControler().playSound("xp");
                return false;
            }
            atraccion = Math.min(420f, atraccion + 700f * delta);
            float k = Math.min(1f, 10f * delta);
            vel.x = MathUtils.lerp(vel.x, dx / dist * atraccion, k);
            vel.y = MathUtils.lerp(vel.y, dy / dist * atraccion, k);
        } else {
            vel.scl(Math.max(0f, 1f - 5f * delta));
        }
        pos.mulAdd(vel, delta);
        return atraido || tiempo < DURACION_MAXIMA;
    }

    public void draw(Batch b) {
        float y = pos.y + MathUtils.sin(tiempo * 5f) * 1.5f;
        float pulso = 1f + MathUtils.sin(tiempo * 8f) * 0.15f;
        float r = dorado ? 1f : 0.45f, g = dorado ? 0.82f : 0.85f, bl = dorado ? 0.3f : 1f;
        GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), pos.x, y, 10f * pulso, r, g, bl, 0.8f);
        if (textura != null) {
            b.setColor(Color.WHITE);
            b.draw(textura, pos.x - 5f, y - 5f, 10f, 10f);
        } else {
            GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), pos.x, y, 3.2f, r, g, bl, 1f);
            GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), pos.x, y, 1.5f, 1f, 1f, 1f, 1f);
        }
        b.setColor(Color.WHITE);
    }

    @Override public void reset() { atraido = false; }
}

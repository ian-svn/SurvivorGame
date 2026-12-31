package io.github.package_game_survival.entidades.efectos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.managers.GraficosProcedurales;

/** Efectos visuales breves y reutilizables: ondas, destellos, rayos y partículas. */
public class EfectoProcedural implements Pool.Poolable {

    public enum Forma { ONDA, DESTELLO, RAYO, PARTICULA }

    private Forma forma;
    private float x, y, x2, y2, radio, duracion, tiempo;
    private final Color color = new Color();

    public void init(Forma forma, float x, float y, float x2, float y2, float radio, float duracion, Color color) {
        this.forma = forma;
        this.x = x; this.y = y; this.x2 = x2; this.y2 = y2;
        this.radio = radio;
        this.duracion = Math.max(0.01f, duracion);
        this.tiempo = 0f;
        this.color.set(color);
    }

    public boolean update(float delta) {
        tiempo += delta;
        if (forma == Forma.PARTICULA) {
            x += x2 * delta;
            y += y2 * delta;
            x2 *= 0.92f;
            y2 *= 0.92f;
        }
        return tiempo < duracion;
    }

    public void draw(Batch b) {
        float t = tiempo / duracion;
        float a = 1f - t;
        switch (forma) {
            case ONDA -> {
                float r = radio * (0.3f + 0.7f * (1f - a * a));
                GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), x, y, r, color.r, color.g, color.b, 0.25f * a);
                GraficosProcedurales.forma(b, GraficosProcedurales.anillo(), x, y, r, color.r, color.g, color.b, a);
            }
            case DESTELLO -> GraficosProcedurales.forma(b, GraficosProcedurales.brillo(), x, y, radio * (1f - 0.4f * t),
                color.r, color.g, color.b, a);
            case PARTICULA -> GraficosProcedurales.forma(b, GraficosProcedurales.circulo(), x, y, radio * a + 0.5f,
                color.r, color.g, color.b, a);
            case RAYO -> {
                int tramos = 5;
                float px = x, py = y;
                for (int i = 1; i <= tramos; i++) {
                    float f = i / (float) tramos;
                    float nx = MathUtils.lerp(x, x2, f), ny = MathUtils.lerp(y, y2, f);
                    if (i < tramos) {
                        nx += MathUtils.random(-6f, 6f);
                        ny += MathUtils.random(-6f, 6f);
                    }
                    float ang = MathUtils.atan2(ny - py, nx - px) * MathUtils.radiansToDegrees;
                    float len = (float) Math.sqrt((nx - px) * (nx - px) + (ny - py) * (ny - py));
                    GraficosProcedurales.rectRotado(b, px, py, len, radio * 2.5f, ang, color.r, color.g, color.b, 0.35f * a);
                    GraficosProcedurales.rectRotado(b, px, py, len, radio, ang, 1f, 1f, 1f, a);
                    px = nx; py = ny;
                }
            }
        }
        b.setColor(Color.WHITE);
    }

    @Override
    public void reset() { tiempo = 0f; }
}

package io.github.package_game_survival.entidades.efectos;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Pool;
import io.github.package_game_survival.standards.TextoCompatible;

public class TextoFlotante implements Pool.Poolable {

    public enum Tipo {
        DANIO(1f, 1f, 1f, 1f),
        CRITICO(1f, 0.85f, 0.15f, 1.35f),
        CURACION(0.35f, 1f, 0.45f, 1f),
        VENENO(0.8f, 0.4f, 1f, 1f),
        DANIO_RECIBIDO(1f, 0.25f, 0.25f, 1.15f);

        final Color color;
        final float escala;
        Tipo(float r, float g, float b, float escala) {
            this.color = new Color(r, g, b, 1f);
            this.escala = escala;
        }
    }

    private static final float DURACION = 0.9f;
    private static final float VELOCIDAD = 28f;

    private final StringBuilder texto = new StringBuilder(16);
    private Tipo tipo = Tipo.DANIO;
    private float x, y, deriva, tiempo;

    public void init(CharSequence contenido, float x, float y, Tipo tipo, BitmapFont fuente) {
        texto.setLength(0);
        texto.append(TextoCompatible.adaptar(contenido, fuente));
        preparar(x, y, tipo);
    }

    public void init(int valor, float x, float y, Tipo tipo) {
        texto.setLength(0);
        if (tipo == Tipo.CURACION) texto.append('+');
        texto.append(valor);
        preparar(x, y, tipo);
    }

    private void preparar(float x, float y, Tipo tipo) {
        this.x = x + MathUtils.random(-4f, 4f);
        this.y = y;
        this.tipo = tipo;
        this.deriva = MathUtils.random(-8f, 8f);
        this.tiempo = 0f;
    }

    /** @return false cuando el texto expiró. */
    public boolean update(float delta) {
        tiempo += delta;
        y += VELOCIDAD * (1f - tiempo / DURACION * 0.6f) * delta;
        x += deriva * delta;
        return tiempo < DURACION;
    }

    public void draw(Batch batch, BitmapFont fuente) {
        float alpha = MathUtils.clamp((DURACION - tiempo) / 0.4f, 0f, 1f);
        float pop = tiempo < 0.1f ? 1.3f - tiempo * 3f : 1f;
        float base = fuente.getData().scaleX;
        fuente.getData().setScale(base * tipo.escala * pop);
        fuente.setColor(0f, 0f, 0f, alpha * 0.8f);
        fuente.draw(batch, texto, x - 60f + 0.8f, y - 0.8f, 120f, Align.center, false);
        fuente.setColor(tipo.color.r, tipo.color.g, tipo.color.b, alpha);
        fuente.draw(batch, texto, x - 60f, y, 120f, Align.center, false);
        fuente.getData().setScale(base);
        fuente.setColor(Color.WHITE);
    }

    @Override
    public void reset() {
        texto.setLength(0);
        tiempo = 0f;
    }
}

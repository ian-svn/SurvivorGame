package io.github.package_game_survival.managers;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/** Formas generadas una sola vez en una textura compartida. Se dibujan con el mismo Batch del mundo. */
public final class GraficosProcedurales {
    private GraficosProcedurales() {}

    private static final int CELDA = 128;
    private static Texture textura;
    private static TextureRegion pixel, circulo, anillo, brillo, cono;

    public static void inicializar() {
        if (textura != null) return;
        Pixmap pm = new Pixmap(CELDA * 5, CELDA, Pixmap.Format.RGBA8888);
        pm.setBlending(Pixmap.Blending.None);
        float c = CELDA / 2f;
        for (int x = 0; x < CELDA; x++) {
            for (int y = 0; y < CELDA; y++) {
                float dx = (x + 0.5f - c) / c, dy = (y + 0.5f - c) / c;
                float d = (float) Math.sqrt(dx * dx + dy * dy);
                poner(pm, 0, x, y, 1f);
                poner(pm, 1, x, y, MathUtils.clamp((1f - d) * c, 0f, 1f));
                poner(pm, 2, x, y, MathUtils.clamp((0.06f - Math.abs(d - 0.93f)) * c, 0f, 1f));
                float g = MathUtils.clamp(1f - d, 0f, 1f);
                poner(pm, 3, x, y, g * g);
                // Cono de 90 grados con vértice en el borde izquierdo, apuntando a la derecha.
                float ux = (x + 0.5f) / CELDA, uy = (y + 0.5f - c) / CELDA;
                float dc = (float) Math.sqrt(ux * ux + uy * uy);
                poner(pm, 4, x, y, (dc <= 1f && Math.abs(uy) <= ux) ? 1f : 0f);
            }
        }
        textura = new Texture(pm);
        textura.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pm.dispose();
        pixel = new TextureRegion(textura, 32, 32, 64, 64);
        circulo = new TextureRegion(textura, CELDA, 0, CELDA, CELDA);
        anillo = new TextureRegion(textura, CELDA * 2, 0, CELDA, CELDA);
        brillo = new TextureRegion(textura, CELDA * 3, 0, CELDA, CELDA);
        cono = new TextureRegion(textura, CELDA * 4, 0, CELDA, CELDA);
    }

    private static void poner(Pixmap pm, int celda, int x, int y, float a) {
        pm.drawPixel(celda * CELDA + x, y, Color.rgba8888(1f, 1f, 1f, a));
    }

    public static TextureRegion pixel() { inicializar(); return pixel; }
    public static TextureRegion circulo() { inicializar(); return circulo; }
    public static TextureRegion anillo() { inicializar(); return anillo; }
    public static TextureRegion brillo() { inicializar(); return brillo; }

    public static Drawable fondo(float r, float g, float b, float a) {
        return new TextureRegionDrawable(pixel()).tint(new Color(r, g, b, a));
    }

    public static void rect(Batch b, float x, float y, float w, float h, float r, float g, float bl, float a) {
        b.setColor(r, g, bl, a);
        b.draw(pixel(), x, y, w, h);
    }

    /** Rectángulo que nace en (x, y) y se extiende {@code largo} en la dirección {@code angulo}. */
    public static void rectRotado(Batch b, float x, float y, float largo, float ancho, float angulo,
                                  float r, float g, float bl, float a) {
        b.setColor(r, g, bl, a);
        b.draw(pixel(), x, y - ancho / 2f, 0, ancho / 2f, largo, ancho, 1f, 1f, angulo);
    }

    public static void cono(Batch b, float x, float y, float largo, float angulo, float r, float g, float bl, float a) {
        cono(b, x, y, largo, angulo, 1f, r, g, bl, a);
    }

    /** {@code anchoRel} 1 = cono de 90 grados; valores menores lo estrechan. */
    public static void cono(Batch b, float x, float y, float largo, float angulo, float anchoRel,
                            float r, float g, float bl, float a) {
        inicializar();
        float h = largo * Math.max(0.15f, anchoRel);
        b.setColor(r, g, bl, a);
        b.draw(cono, x, y - h / 2f, 0, h / 2f, largo, h, 1f, 1f, angulo);
    }

    public static void forma(Batch b, TextureRegion region, float cx, float cy, float radio,
                             float r, float g, float bl, float a) {
        b.setColor(r, g, bl, a);
        b.draw(region, cx - radio, cy - radio, radio * 2f, radio * 2f);
    }

    public static void telegrafoCirculo(Batch b, float cx, float cy, float radio, float progreso) {
        forma(b, circulo(), cx, cy, radio, 1f, 0.1f, 0.1f, 0.18f);
        forma(b, circulo(), cx, cy, radio * progreso, 1f, 0.15f, 0.1f, 0.35f);
        forma(b, anillo(), cx, cy, radio, 1f, 0.3f, 0.25f, 0.8f);
        b.setColor(Color.WHITE);
    }

    public static void telegrafoRect(Batch b, float x, float y, float largo, float ancho, float angulo, float progreso) {
        rectRotado(b, x, y, largo, ancho, angulo, 1f, 0.1f, 0.1f, 0.2f);
        rectRotado(b, x, y, largo * progreso, ancho, angulo, 1f, 0.15f, 0.1f, 0.4f);
        b.setColor(Color.WHITE);
    }

    public static void dispose() {
        if (textura != null) {
            textura.dispose();
            textura = null;
        }
    }
}

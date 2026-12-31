package io.github.package_game_survival.habilidades;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import io.github.package_game_survival.entidades.efectos.Proyectil;
import io.github.package_game_survival.entidades.seres.SerVivo;
import io.github.package_game_survival.interfaces.IMundoJuego;
import io.github.package_game_survival.managers.Audio.AudioManager;
import io.github.package_game_survival.managers.GraficosProcedurales;

/** Varias flechas en abanico. Un impacto por flecha, sin multihit. */
public class AtaqueAbanicoFlechas extends AtaqueBase {

    private final int cantidad;
    private final float spreadGrados;
    private final float velocidad;
    private final Vector2 origen = new Vector2();
    private final Vector2 direccion = new Vector2();

    public AtaqueAbanicoFlechas(float cooldown, float duracionCasteo, int danio, float rango,
                                Class<? extends SerVivo> objetivo, int cantidad, float spreadGrados, float velocidad) {
        super(cooldown, duracionCasteo, danio, rango, objetivo);
        this.cantidad = Math.max(1, cantidad);
        this.spreadGrados = spreadGrados;
        this.velocidad = velocidad;
    }

    @Override
    protected void onInicioCasteo(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        origen.set(atacante.getPuntoDebilX(), atacante.getPuntoDebilY());
        direccion.set(destino).sub(origen).nor();
        if (direccion.isZero()) direccion.set(1, 0);
    }

    @Override
    protected void ejecutarGolpe(SerVivo atacante, Vector2 destino, IMundoJuego mundo) {
        float base = direccion.angleDeg();
        float half = spreadGrados * 0.5f;
        int dmg = calcularDanio(atacante);
        float vida = rango / velocidad + 0.12f;
        for (int i = 0; i < cantidad; i++) {
            float t = cantidad == 1 ? 0.5f : i / (float) (cantidad - 1);
            float a = base - half + spreadGrados * t;
            mundo.crearProyectil().init(Proyectil.Tipo.FLECHA, origen.x, origen.y,
                MathUtils.cosDeg(a), MathUtils.sinDeg(a), velocidad, dmg,
                atacante, claseObjetivo, vida, 0f, 0f);
        }
        AudioManager.getControler().playSound("disparo");
    }

    @Override
    protected void dibujarFormaTelegrafo(Batch batch, float progreso) {
        float base = direccion.angleDeg();
        float half = spreadGrados * 0.5f;
        GraficosProcedurales.cono(batch, origen.x, origen.y, rango, base, spreadGrados / 90f,
            1f, 0.2f, 0.12f, 0.18f + progreso * 0.22f);
        for (int i = 0; i < cantidad; i++) {
            float t = cantidad == 1 ? 0.5f : i / (float) (cantidad - 1);
            float a = base - half + spreadGrados * t;
            GraficosProcedurales.rectRotado(batch, origen.x, origen.y, rango * (0.35f + 0.65f * progreso),
                1.6f, a, 1f, 0.25f, 0.15f, 0.35f + progreso * 0.4f);
        }
        batch.setColor(1f, 1f, 1f, 1f);
    }
}
